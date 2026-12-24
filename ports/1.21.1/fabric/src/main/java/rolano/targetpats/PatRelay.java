package rolano.targetpats;
import java.util.*;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.*;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
public final class PatRelay implements ModInitializer {
    public record Request(int target, boolean right) implements CustomPacketPayload {
        public static final Type<Request> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("patpat_fgm_support","request_v1"));
        public static final StreamCodec<RegistryFriendlyByteBuf,Request> CODEC=StreamCodec.of((b,p)->{b.writeInt(p.target); b.writeBoolean(p.right);}, b->{requireSize(b,5); return new Request(b.readInt(),readBoolean(b));});
        public Type<Request> type(){return TYPE;}
    }
    public record Opt(boolean allowed) implements CustomPacketPayload {
        public static final Type<Opt> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("patpat_fgm_support","opt_v1"));
        public static final StreamCodec<RegistryFriendlyByteBuf,Opt> CODEC=StreamCodec.of((b,p)->b.writeBoolean(p.allowed),b->{requireSize(b,1); return new Opt(readBoolean(b));});
        public Type<Opt> type(){return TYPE;}
    }
    public record Effect(int target,boolean right) implements CustomPacketPayload {
        public static final Type<Effect> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("patpat_fgm_support","effect_v1"));
        public static final StreamCodec<RegistryFriendlyByteBuf,Effect> CODEC=StreamCodec.of((b,p)->{b.writeInt(p.target); b.writeBoolean(p.right);},b->{requireSize(b,5); return new Effect(b.readInt(),readBoolean(b));});
        public Type<Effect> type(){return TYPE;}
    }
    public record Reduced(int target) implements CustomPacketPayload {
        public static final Type<Reduced> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("patpat_fgm_support","reduced_v1"));
        public static final StreamCodec<RegistryFriendlyByteBuf,Reduced> CODEC=StreamCodec.of((b,p)->b.writeInt(p.target),b->{requireSize(b,4); return new Reduced(b.readInt());});
        public Type<Reduced> type(){return TYPE;}
    }
    private static void requireSize(RegistryFriendlyByteBuf b,int bytes) {
        if(b.readableBytes()!=bytes)throw new IllegalArgumentException("Invalid targeted-pat payload length");
    }
    private static boolean readBoolean(RegistryFriendlyByteBuf b) {
        int value=b.readUnsignedByte();
        if(value>1)throw new IllegalArgumentException("Invalid targeted-pat boolean: "+value);
        return value==1;
    }
    private final Set<UUID> blocked=new HashSet<>();
    private final Map<UUID,Long> cooldown=new HashMap<>();
    public void onInitialize(){
        PayloadTypeRegistry.playC2S().register(Request.TYPE,Request.CODEC);
        PayloadTypeRegistry.playC2S().register(Opt.TYPE,Opt.CODEC);
        PayloadTypeRegistry.playS2C().register(Effect.TYPE,Effect.CODEC);
        PayloadTypeRegistry.playS2C().register(Reduced.TYPE,Reduced.CODEC);
        ServerPlayConnectionEvents.DISCONNECT.register((h,s)->{blocked.remove(h.player.getUUID());cooldown.remove(h.player.getUUID());});
        ServerPlayNetworking.registerGlobalReceiver(Opt.TYPE,(p,c)->{if(p.allowed)blocked.remove(c.player().getUUID());else blocked.add(c.player().getUUID());});
        ServerPlayNetworking.registerGlobalReceiver(Request.TYPE,(p,c)->{
            ServerPlayer from=c.player();
            if(from.isSpectator()||!from.isAlive()||!ServerPlayNetworking.canSend(from,Effect.TYPE))return;
            long now=System.nanoTime();
            if(now-cooldown.getOrDefault(from.getUUID(),now-1_000_000_000L)<200_000_000L)return;
            cooldown.put(from.getUUID(),now);
            if(!(from.serverLevel().getEntity(p.target) instanceof ServerPlayer to)||to==from||!to.isAlive()||to.isSpectator()||to.getBoundingBox().distanceToSqr(from.getEyePosition())>Math.pow(from.entityInteractionRange()+0.5,2)||to.isInvisibleTo(from)||!from.hasLineOfSight(to))return;
            if(blocked.contains(to.getUUID())){
                if(ServerPlayNetworking.canSend(from,Reduced.TYPE))ServerPlayNetworking.send(from,new Reduced(to.getId()));
                return;
            }
            for(ServerPlayer receiver:from.serverLevel().players())if(receiver.distanceToSqr(to)<=48*48 && ServerPlayNetworking.canSend(receiver,Effect.TYPE))ServerPlayNetworking.send(receiver,new Effect(to.getId(),p.right));
        });
    }
}
