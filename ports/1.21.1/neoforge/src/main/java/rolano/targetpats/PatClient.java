package rolano.targetpats;
import java.util.*;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.Camera;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.common.NeoForge;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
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

@Mod(value="patpat_fgm_support",dist=Dist.CLIENT)
public final class PatClient {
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
    private static final boolean CLIENT_MODS=MixinGate.hasClientMods();
    private static boolean optSent;
    private KeyMapping settingsKey;
    public PatClient(ModContainer container,IEventBus bus){
        if(!CLIENT_MODS)return;
        container.registerExtensionPoint(IConfigScreenFactory.class, (owner, parent)->new PatSettingsScreen(parent));
        bus.addListener((FMLClientSetupEvent event)->event.enqueueWork(PatPreferences::load));
        bus.addListener((RegisterKeyMappingsEvent event)->{
            settingsKey=new KeyMapping("key.patpat_fgm_support.open_settings",InputConstants.Type.KEYSYM,GLFW.GLFW_KEY_UNKNOWN,"key.categories.patpat_fgm_support");
            event.register(settingsKey);
        });
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingIn e)->reset());
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e)->reset());
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e)->{
            var c=Minecraft.getInstance();
            if(c.player!=null&&c.level!=null&&(!optSent||!canSend(PatRelay.Opt.TYPE)))sendOpt();
            while(settingsKey!=null&&settingsKey.consumeClick()){
                if(c.player!=null&&c.screen==null)c.setScreen(new PatSettingsScreen(null));
            }
            var key=PatPatClientKeybindingManager.getPatKeybinding();
            if(c.level==null||c.screen!=null||key==null||!key.isDown())heldTarget=null;
        });
    }
    static void handleEffect(PatRelay.Effect p){
        if(!CLIENT_MODS)return;
        var client=Minecraft.getInstance();
        if(client.level!=null&&client.level.getEntity(p.target()) instanceof Player to
           &&(to!=client.player||allowed())) playEffect(to,p.right());
    }
    static void handleReduced(PatRelay.Reduced p){
        if(!CLIENT_MODS)return;
        var client=Minecraft.getInstance();
        if(client.level!=null&&client.level.getEntity(p.target()) instanceof Player target&&client.player!=null){
            pending.remove(target.getUUID());
            PatPatClientRenderer.registerClientPacket(new PatPatClientRenderer.PacketPat(target,PlayerConfig.currentSession(),client.player,false));
        }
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
    private static boolean canSend(CustomPacketPayload.Type<?> type){
        var connection=Minecraft.getInstance().getConnection();
        return connection!=null&&connection.hasChannel(type);
    }
    private static void sendOpt(){
        optSent=canSend(PatRelay.Opt.TYPE);
        if(optSent)PacketDistributor.sendToServer(new PatRelay.Opt(allowed()));
    }
    public static void begin(Camera camera){frameCamera=camera.getPosition();hits.clear();long now=System.nanoTime();pulses.entrySet().removeIf(x->now-x.getValue().start>330_000_000L);pending.entrySet().removeIf(x->now-x.getValue().sent>PENDING_NANOS);}
    public static void end(){frameCamera=null;completed=System.nanoTime();}
    public static void part(UUID who,PoseStack pose,WildfireModelRenderer.ModelBox box,boolean right,MultiBufferSource nodes,int light){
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
                    SidePatHand.submit(pose,nodes,light,min.z,contact,right,t);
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
            if(hit!=null&&hit.distance<=client.player.entityInteractionRange())heldContact=hit.contact;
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
        if(canSend(PatRelay.Request.TYPE))PacketDistributor.sendToServer(new PatRelay.Request(target.getId(),heldRight));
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
