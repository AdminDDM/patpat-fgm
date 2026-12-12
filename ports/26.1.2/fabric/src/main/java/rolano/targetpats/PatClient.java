package rolano.targetpats;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.fabric.api.client.networking.v1.*;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import org.lwjgl.glfw.GLFW;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.*;
import java.lang.Math;
import com.wildfire.client.render.*;
import com.wildfire.api.Gender;
import net.lopymine.patpat.client.manager.PatPatClientManager;
import net.lopymine.patpat.client.keybinding.PatPatClientKeybindingManager;
import net.lopymine.patpat.client.config.resourcepack.PlayerConfig;
import net.lopymine.patpat.client.render.PatPatClientRenderer;

public final class PatClient implements ClientModInitializer {
    public static final WeakHashMap<GenderRenderState,UUID> owners=new WeakHashMap<>();
    private static final Map<UUID,Hit[]> hits=new HashMap<>();
    private static final Map<UUID,Pulse> pulses=new HashMap<>();
    private static final Path FILE=FabricLoader.getInstance().getConfigDir().resolve("patpat-fgm-support.properties");
    private record Hit(Matrix4f inverse,Vector3f min,Vector3f max) {}
    private record Pulse(boolean right,long start) {}
    private static Vec3 frameCamera;
    private static long completed;
    private static UUID heldTarget;
    private static boolean heldRight;
    private static boolean allowed=true;
    public void onInitializeClient(){
        if(!MixinGate.hasClientMods())return;
        try{allowed=!Files.exists(FILE)||!Files.readString(FILE).strip().equals("false");}catch(IOException ignored){}
        var toggleKey=KeyMappingHelper.registerKeyMapping(new KeyMapping("key.patpat_fgm_support.toggle_targeted_pats",InputConstants.Type.KEYSYM,GLFW.GLFW_KEY_UNKNOWN,KeyMapping.Category.register(Identifier.fromNamespaceAndPath("patpat_fgm_support","controls"))));
        ClientPlayConnectionEvents.JOIN.register((h,s,c)->{reset();sendOpt();});
        ClientPlayConnectionEvents.DISCONNECT.register((h,c)->reset());
        ClientTickEvents.END_CLIENT_TICK.register(c->{
            while(toggleKey.consumeClick()){
                if(c.player!=null&&c.screen==null){
                    toggle();
                    c.gui.setOverlayMessage(Component.translatable(allowed?"message.patpat_fgm_support.allowed":"message.patpat_fgm_support.blocked"),false);
                }
            }
            var key=PatPatClientKeybindingManager.getPatKeybinding();
            if(c.level==null||c.screen!=null||key==null||!key.isDown())heldTarget=null;
        });
        ClientPlayNetworking.registerGlobalReceiver(PatRelay.Effect.TYPE,(p,c)->{
            if(c.client().level!=null&&c.client().level.getEntity(p.target()) instanceof Player to
               &&(to!=c.player()||allowed)) playEffect(to,p.right());
        });
        ClientPlayNetworking.registerGlobalReceiver(PatRelay.Reduced.TYPE,(p,c)->{
            if(c.client().level!=null && c.client().level.getEntity(p.target()) instanceof Player target && c.player()!=null)
                PatPatClientRenderer.registerClientPacket(new PatPatClientRenderer.PacketPat(target,PlayerConfig.currentSession(),c.player(),false));
        });
    }
    private static void reset(){hits.clear();pulses.clear();owners.clear();completed=0;frameCamera=null;heldTarget=null;}
    private static void playEffect(Player target,boolean right){
        PatPatClientManager.removePatEntity(target);
        pulses.put(target.getUUID(),new Pulse(right,System.nanoTime()));
    }
    public static boolean allowed(){return allowed;}
    public static void toggle(){
        allowed=!allowed;
        try{Files.createDirectories(FILE.getParent());Files.writeString(FILE,Boolean.toString(allowed));}catch(IOException ignored){}
        if(!allowed&&Minecraft.getInstance().player!=null)pulses.remove(Minecraft.getInstance().player.getUUID());
        sendOpt();
    }
    private static void sendOpt(){if(ClientPlayNetworking.canSend(PatRelay.Opt.TYPE))ClientPlayNetworking.send(new PatRelay.Opt(allowed));}
    public static void begin(LevelRenderState state){frameCamera=state.cameraRenderState.pos;hits.clear();pulses.entrySet().removeIf(x->System.nanoTime()-x.getValue().start>330_000_000L);}
    public static void end(){frameCamera=null;completed=System.nanoTime();}
    public static void part(GenderRenderState owner,PoseStack pose,WildfireModelRenderer.ModelBox box,boolean right){
        UUID who=owners.get(owner);
        if(frameCamera==null||who==null||box==null||owner.gender!=Gender.FEMALE)return;
        var toWorld=new Matrix4f(pose.last().pose());
        var camera=Minecraft.getInstance().gameRenderer.getMainCamera();
        Vec3 delta=frameCamera.subtract(camera.position());
        toWorld.translateLocal((float)delta.x,(float)delta.y,(float)delta.z);
        Vector3f a=new Vector3f(box.posX1/16,box.posY1/16,box.posZ1/16),b=new Vector3f(box.posX2/16,box.posY2/16,box.posZ2/16);
        hits.computeIfAbsent(who,k->new Hit[2])[right?1:0]=new Hit(toWorld.invert(),new Vector3f(a).min(b),new Vector3f(a).max(b));
        Pulse pulse=pulses.get(who);
        if(pulse!=null&&pulse.right==right){
            double t=(System.nanoTime()-pulse.start)/330_000_000.0;
            if(t>=0&&t<1){
                float amount=(float)(Math.sin(Math.PI*t)*0.20);
                pose.scale(1+amount*0.15f,1-amount,1-amount*0.55f);
            }
        }
    }
    public static boolean tryPat(Player target){
        var client=Minecraft.getInstance();
        if(client.player==null||System.nanoTime()-completed>250_000_000L)return false;
        Hit[] parts=hits.get(target.getUUID());
        if(parts==null){heldTarget=null;return false;}
        boolean rightSide;
        if(target.getUUID().equals(heldTarget)&&parts[heldRight?1:0]!=null)rightSide=heldRight;
        else{
            heldTarget=null;
            var dir=client.gameRenderer.getMainCamera().forwardVector();
            float left=distance(parts[0],dir),right=distance(parts[1],dir),near=Math.min(left,right);
            if(!Float.isFinite(near)||near>client.player.entityInteractionRange())return false;
            rightSide=right<left;
            heldTarget=target.getUUID();
            heldRight=rightSide;
        }
        if(ClientPlayNetworking.canSend(PatRelay.Request.TYPE))ClientPlayNetworking.send(new PatRelay.Request(target.getId(),rightSide));
        else playEffect(target,rightSide);
        return true;
    }
    private static float distance(Hit h,Vector3fc dir){
        if(h==null)return Float.POSITIVE_INFINITY;
        var origin=h.inverse.transformPosition(new Vector3f());
        var direction=h.inverse.transformDirection(new Vector3f(dir));
        if(direction.z<0)return Float.POSITIVE_INFINITY;
        Vector2f bounds=new Vector2f();
        return Intersectionf.intersectRayAab(origin,direction,h.min,h.max,bounds)&&bounds.y>=0?Math.max(0,bounds.x):Float.POSITIVE_INFINITY;
    }
}
