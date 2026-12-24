package rolano.targetpats;
import java.util.*;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.*;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Camera;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import org.lwjgl.glfw.GLFW;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.*;
import java.lang.Math;
import com.wildfire.render.*;

import net.lopymine.patpat.client.manager.PatPatClientManager;
import net.lopymine.patpat.client.keybinding.PatPatClientKeybindingManager;
import net.lopymine.patpat.client.config.resourcepack.PlayerConfig;
import net.lopymine.patpat.client.render.PatPatClientRenderer;

public final class PatClient implements ClientModInitializer {
    private static final Map<UUID,Hit[]> hits=new HashMap<>();
    private static final Map<UUID,Pulse> pulses=new HashMap<>();
    private record Hit(Matrix4f inverse,Vector3f min,Vector3f max) {}
    private record Pulse(boolean right,long start,Vector3f contact) {}
    private record Pending(boolean right,long sent,Vector3f contact) {}
    private record RayHit(float distance,Vector3f contact) {}
    private static final Map<UUID,Pending> pending=new HashMap<>();
    private static final long PENDING_NANOS=1_000_000_000L;
    private static Vec3 frameCamera;
    private static long completed;
    private static UUID heldTarget;
    private static boolean heldRight;
    private static Vector3f heldContact;
    private static boolean optSent;
    public void onInitializeClient(){
        PatPreferences.load();
        if(!MixinGate.hasClientMods())return;
        ClientPlayConnectionEvents.JOIN.register((h,s,c)->{reset();sendOpt();});
        ClientPlayConnectionEvents.DISCONNECT.register((h,c)->reset());
        var settingsKey=KeyBindingHelper.registerKeyBinding(new KeyMapping("key.patpat_fgm_support.open_settings",InputConstants.Type.KEYSYM,GLFW.GLFW_KEY_UNKNOWN,"key.categories.patpat_fgm_support"));
        ClientTickEvents.END_CLIENT_TICK.register(c->{
            if(c.player!=null&&c.level!=null&&(!optSent||!canSend(PatRelay.Opt.TYPE)))sendOpt();
            while(settingsKey.consumeClick()){
                if(c.player!=null&&c.screen==null)c.setScreen(new PatSettingsScreen(null));
            }
            var key=PatPatClientKeybindingManager.getPatKeybinding();
            if(c.level==null||c.screen!=null||key==null||!key.isDown())heldTarget=null;
        });
        ClientPlayNetworking.registerGlobalReceiver(PatRelay.Effect.TYPE,(p,c)->{
            if(c.client().level!=null&&c.client().level.getEntity(p.target()) instanceof Player to
               &&(to!=c.player()||allowed())) playEffect(to,p.right());
        });
        ClientPlayNetworking.registerGlobalReceiver(PatRelay.Reduced.TYPE,(p,c)->{
            if(c.client().level!=null && c.client().level.getEntity(p.target()) instanceof Player target && c.player()!=null) {
                pending.remove(target.getUUID());
                PatPatClientRenderer.registerClientPacket(new PatPatClientRenderer.PacketPat(target,PlayerConfig.currentSession(),c.player(),false));
            }
        });
    }
    private static void reset(){hits.clear();pulses.clear();pending.clear();completed=0;frameCamera=null;heldTarget=null;optSent=false;}
    private static void playEffect(Player target,boolean right){
        PatPatClientManager.removePatEntity(target);
        UUID id=target.getUUID();
        long now=System.nanoTime();
        Pending request=pending.get(id);
        Vector3f contact=null;
        if(request!=null&&request.right==right&&now-request.sent<=PENDING_NANOS){
            pending.remove(id);
            contact=request.contact;
        }
        pulses.put(id,new Pulse(right,now,contact));
        TargetedPatSound.play(target);
    }
    public static boolean allowed(){return PatPreferences.allowed();}
    public static void toggle(){
        PatPreferences.toggleAllowed();
        if(!allowed()&&Minecraft.getInstance().player!=null)pulses.remove(Minecraft.getInstance().player.getUUID());
        sendOpt();
    }
    private static boolean canSend(net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<?> type){
        return Minecraft.getInstance().getConnection()!=null&&ClientPlayNetworking.canSend(type);
    }
    private static void sendOpt(){
        optSent=canSend(PatRelay.Opt.TYPE);
        if(optSent)ClientPlayNetworking.send(new PatRelay.Opt(allowed()));
    }
    public static void begin(Camera camera){frameCamera=camera.getPosition();hits.clear();long now=System.nanoTime();pulses.entrySet().removeIf(x->now-x.getValue().start>330_000_000L);pending.entrySet().removeIf(x->now-x.getValue().sent>PENDING_NANOS);}
    public static void end(){frameCamera=null;completed=System.nanoTime();}
    public static void part(UUID who,PoseStack pose,WildfireModelRenderer.ModelBox box,boolean right,MultiBufferSource buffers,int light){
        if(frameCamera==null||who==null||box==null)return;
        var toWorld=new Matrix4f(pose.last().pose());
        var camera=Minecraft.getInstance().gameRenderer.getMainCamera();
        Vec3 delta=frameCamera.subtract(camera.getPosition());
        toWorld.translateLocal((float)delta.x,(float)delta.y,(float)delta.z);
        Vector3f a=new Vector3f(box.posX1/16,box.posY1/16,box.posZ1/16),b=new Vector3f(box.posX2/16,box.posY2/16,box.posZ2/16);
        Vector3f min=new Vector3f(a).min(b),max=new Vector3f(a).max(b);
        hits.computeIfAbsent(who,k->new Hit[2])[right?1:0]=new Hit(toWorld.invert(),min,max);
        Pulse pulse=pulses.get(who);
        if(pulse!=null&&pulse.right==right){
            double t=(System.nanoTime()-pulse.start)/330_000_000.0;
            if(t>=0&&t<1){
                float amount=(float)(Math.sin(Math.PI*t)*0.20);
                pose.scale(1+amount*0.15f,1-amount,1-amount*0.55f);
                if(PatPreferences.hand()){
                    Vector3f contact=pulse.contact!=null?pulse.contact:
                        new Vector3f((min.x+max.x)*0.5f,(min.y+max.y)*0.5f,min.z);
                    SidePatHand.submit(pose,buffers,light,min.z,contact,right,t);
                }
            }
        }
    }
    public static boolean tryPat(Player target){
        var client=Minecraft.getInstance();
        if(client.player==null||System.nanoTime()-completed>250_000_000L)return false;
        Hit[] parts=hits.get(target.getUUID());
        if(parts==null){heldTarget=null;return false;}
        var dir=client.gameRenderer.getMainCamera().getLookVector();
        if(target.getUUID().equals(heldTarget)&&parts[heldRight?1:0]!=null){
            RayHit hit=intersection(parts[heldRight?1:0],dir);
            if(hit==null||hit.distance>client.player.entityInteractionRange()){heldTarget=null;return false;}
            heldContact=hit.contact;
        }else{
            heldTarget=null;
            RayHit left=intersection(parts[0],dir),right=intersection(parts[1],dir);
            RayHit nearest=(right!=null&&(left==null||right.distance<left.distance))?right:left;
            if(nearest==null||nearest.distance>client.player.entityInteractionRange())return false;
            heldRight=nearest==right;
            heldContact=nearest.contact;
            heldTarget=target.getUUID();
        }
        pending.put(target.getUUID(),new Pending(heldRight,System.nanoTime(),heldContact));
        if(canSend(PatRelay.Request.TYPE))ClientPlayNetworking.send(new PatRelay.Request(target.getId(),heldRight));
        else playEffect(target,heldRight);
        return true;
    }
    private static RayHit intersection(Hit h,Vector3fc dir){
        if(h==null)return null;
        var origin=h.inverse.transformPosition(new Vector3f());
        var direction=h.inverse.transformDirection(new Vector3f(dir));
        if(direction.z<0)return null;
        Vector2f bounds=new Vector2f();
        if(!Intersectionf.intersectRayAab(origin,direction,h.min,h.max,bounds)||bounds.y<0)return null;
        float distance=Math.max(0,bounds.x);
        return new RayHit(distance,origin.fma(distance,direction).max(h.min).min(h.max));
    }
}
