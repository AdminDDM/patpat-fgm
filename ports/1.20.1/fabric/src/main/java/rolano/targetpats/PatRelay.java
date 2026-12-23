package rolano.targetpats;

import java.util.*;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;

public final class PatRelay implements ModInitializer {
    static final ResourceLocation REQUEST=id("request_v1"), OPT=id("opt_v1"), EFFECT=id("effect_v1"), REDUCED=id("reduced_v1");
    private final Set<UUID> blocked=new HashSet<>();
    private final Map<UUID,Long> cooldown=new HashMap<>();
    private static ResourceLocation id(String key){return new ResourceLocation("patpat_fgm_support",key);}
    static FriendlyByteBuf intBuffer(int value){var b=PacketByteBufs.create();b.writeInt(value);return b;}
    static FriendlyByteBuf boolBuffer(boolean value){var b=PacketByteBufs.create();b.writeBoolean(value);return b;}
    static FriendlyByteBuf pairBuffer(int id,boolean right){var b=intBuffer(id);b.writeBoolean(right);return b;}

    @Override public void onInitialize(){
        ServerPlayConnectionEvents.DISCONNECT.register((h,s)->{blocked.remove(h.player.getUUID());cooldown.remove(h.player.getUUID());});
        ServerPlayNetworking.registerGlobalReceiver(OPT,(server,from,h,b,s)->{
            if(b.readableBytes()!=1)return;
            int allowed=b.readUnsignedByte();if(allowed>1)return;
            server.execute(()->{
                if(!ServerPlayNetworking.canSend(from,EFFECT))return;
                if(allowed==1)blocked.remove(from.getUUID());else blocked.add(from.getUUID());
            });
        });
        ServerPlayNetworking.registerGlobalReceiver(REQUEST,(server,from,h,b,s)->{
            if(b.readableBytes()!=5)return;
            int target=b.readInt();int side=b.readUnsignedByte();if(side>1)return;
            server.execute(()->targeted(from,target,side==1));
        });
    }

    private void targeted(ServerPlayer from,int id,boolean right){
        if(from.isSpectator()||!from.isAlive()||!ServerPlayNetworking.canSend(from,EFFECT))return;
        long now=System.nanoTime();
        if(now-cooldown.getOrDefault(from.getUUID(),now-1_000_000_000L)<200_000_000L)return;
        cooldown.put(from.getUUID(),now);
        if(!(from.serverLevel().getEntity(id) instanceof ServerPlayer to)||to==from||!to.isAlive()||to.isSpectator()||!inReach(from,to)||!from.hasLineOfSight(to))return;
        if(blocked.contains(to.getUUID())){
            if(ServerPlayNetworking.canSend(from,REDUCED))ServerPlayNetworking.send(from,REDUCED,intBuffer(id));
            return;
        }
        for(ServerPlayer receiver:from.serverLevel().players())if(receiver.distanceToSqr(to)<=48*48&&ServerPlayNetworking.canSend(receiver,EFFECT))
            ServerPlayNetworking.send(receiver,EFFECT,pairBuffer(id,right));
    }

    private static boolean inReach(ServerPlayer from,ServerPlayer to){
        var eye=from.getEyePosition();var box=to.getBoundingBox();
        double reach=(from.isCreative()?6.0:3.0)+0.5;
        return eye.distanceToSqr(Mth.clamp(eye.x,box.minX,box.maxX),Mth.clamp(eye.y,box.minY,box.maxY),Mth.clamp(eye.z,box.minZ,box.maxZ))<=reach*reach;
    }
}
