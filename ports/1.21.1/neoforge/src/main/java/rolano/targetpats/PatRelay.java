package rolano.targetpats;
import java.util.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
@Mod("patpat_fgm_support")
public final class PatRelay {
    public record Request(int target, boolean right) implements CustomPacketPayload {
        public static final Type<Request> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("patpat_fgm_support","request_v1"));
        public static final StreamCodec<RegistryFriendlyByteBuf,Request> CODEC=StreamCodec.of((b,p)->{b.writeInt(p.target); b.writeBoolean(p.right);}, b->new Request(b.readInt(),b.readBoolean()));
        public Type<Request> type(){return TYPE;}
    }
    public record Opt(boolean allowed) implements CustomPacketPayload {
        public static final Type<Opt> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("patpat_fgm_support","opt_v1"));
        public static final StreamCodec<RegistryFriendlyByteBuf,Opt> CODEC=StreamCodec.of((b,p)->b.writeBoolean(p.allowed),b->new Opt(b.readBoolean()));
        public Type<Opt> type(){return TYPE;}
    }
    public record Effect(int target,boolean right) implements CustomPacketPayload {
        public static final Type<Effect> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("patpat_fgm_support","effect_v1"));
        public static final StreamCodec<RegistryFriendlyByteBuf,Effect> CODEC=StreamCodec.of((b,p)->{b.writeInt(p.target); b.writeBoolean(p.right);},b->new Effect(b.readInt(),b.readBoolean()));
        public Type<Effect> type(){return TYPE;}
    }
    public record Reduced(int target) implements CustomPacketPayload {
        public static final Type<Reduced> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("patpat_fgm_support","reduced_v1"));
        public static final StreamCodec<RegistryFriendlyByteBuf,Reduced> CODEC=StreamCodec.of((b,p)->b.writeInt(p.target),b->new Reduced(b.readInt()));
        public Type<Reduced> type(){return TYPE;}
    }
    private final Set<UUID> blocked=new HashSet<>();
    private final Map<UUID,Long> cooldown=new HashMap<>();
    public PatRelay(IEventBus bus) {
        bus.addListener(this::register);
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent e)->{
            blocked.remove(e.getEntity().getUUID());
            cooldown.remove(e.getEntity().getUUID());
        });
    }
    private void register(RegisterPayloadHandlersEvent e) {
        var registrar=e.registrar("1").optional();
        registrar.playToClient(Effect.TYPE,Effect.CODEC,(packet,context)->PatClient.handleEffect(packet));
        registrar.playToClient(Reduced.TYPE,Reduced.CODEC,(packet,context)->PatClient.handleReduced(packet));
        registrar.playToServer(Opt.TYPE,Opt.CODEC,(p,c)->{
            if(p.allowed)blocked.remove(c.player().getUUID());else blocked.add(c.player().getUUID());
        });
        registrar.playToServer(Request.TYPE,Request.CODEC,(p,c)->{
            if(!(c.player() instanceof ServerPlayer from))return;
            if(from.isSpectator()||!from.isAlive()||!from.connection.hasChannel(Effect.TYPE.id()))return;
            long now=System.nanoTime();
            if(now-cooldown.getOrDefault(from.getUUID(),now-1_000_000_000L)<200_000_000L)return;
            cooldown.put(from.getUUID(),now);
            if(!(from.level().getEntity(p.target) instanceof ServerPlayer to)||to==from||!to.isAlive()||to.isSpectator()||to.getBoundingBox().distanceToSqr(from.getEyePosition())>Math.pow(from.entityInteractionRange()+0.5,2)||!from.hasLineOfSight(to))return;
            if(blocked.contains(to.getUUID())){
                if(from.connection.hasChannel(Reduced.TYPE.id()))PacketDistributor.sendToPlayer(from,new Reduced(to.getId()));
                return;
            }
            for(ServerPlayer receiver:from.serverLevel().players())if(receiver.distanceToSqr(to)<=48*48 && receiver.connection.hasChannel(Effect.TYPE.id()))PacketDistributor.sendToPlayer(receiver,new Effect(to.getId(),p.right));
        });
    }
}
