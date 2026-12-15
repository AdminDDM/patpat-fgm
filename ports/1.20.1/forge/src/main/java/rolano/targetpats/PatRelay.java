package rolano.targetpats;
import java.util.*;
import java.util.function.BiConsumer;
import io.netty.buffer.Unpooled;
import net.minecraft.network.Connection;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundCustomPayloadPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.extensions.IForgePlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLLoader;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.event.EventNetworkChannel;

@Mod("patpat_fgm_support")
public final class PatRelay {
    static final ResourceLocation REQUEST=id("request_v1"), OPT=id("opt_v1"), EFFECT=id("effect_v1"), REDUCED=id("reduced_v1");
    private static final Map<ResourceLocation,EventNetworkChannel> channels=new HashMap<>();
    private final Set<UUID> blocked=new HashSet<>();
    private final Map<UUID,Long> cooldown=new HashMap<>();
    private static ResourceLocation id(String key){return new ResourceLocation("patpat_fgm_support",key);}
    static FriendlyByteBuf buffer(){return new FriendlyByteBuf(Unpooled.buffer());}
    static FriendlyByteBuf intBuffer(int value){var out=buffer();out.writeInt(value);return out;}
    static FriendlyByteBuf boolBuffer(boolean value){var out=buffer();out.writeBoolean(value);return out;}
    static FriendlyByteBuf pairBuffer(int id,boolean right){var out=intBuffer(id);out.writeBoolean(right);return out;}
    static boolean has(ResourceLocation id,Connection connection){
        return channels.get(id).isRemotePresent(connection)||NetworkHooks.getChannelList(connection).getRemoteLocations().contains(id);
    }
    public PatRelay() {
        channel(REQUEST,NetworkDirection.PLAY_TO_SERVER,5,(buffer,context)->{
            int id=buffer.readInt();
            boolean right=buffer.readBoolean();
            context.enqueueWork(()->targeted(context.getSender(),id,right));
        });
        channel(OPT,NetworkDirection.PLAY_TO_SERVER,1,(buffer,context)->{
            boolean allowed=buffer.readBoolean();
            context.enqueueWork(()->{
                var from=context.getSender();
                if(from==null)return;
                if(allowed)blocked.remove(from.getUUID());else blocked.add(from.getUUID());
            });
        });
        channel(EFFECT,NetworkDirection.PLAY_TO_CLIENT,5,(buffer,context)->{
            int id=buffer.readInt();
            boolean right=buffer.readBoolean();
            if(FMLLoader.getDist().isClient())context.enqueueWork(()->PatClient.receiveEffect(id,right));
        });
        channel(REDUCED,NetworkDirection.PLAY_TO_CLIENT,4,(buffer,context)->{
            int id=buffer.readInt();
            if(FMLLoader.getDist().isClient())context.enqueueWork(()->PatClient.receiveReduced(id));
        });
        MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent e)->{
            blocked.remove(e.getEntity().getUUID());
            cooldown.remove(e.getEntity().getUUID());
        });
        if(FMLLoader.getDist().isClient())PatClient.register();
    }
    private static void channel(ResourceLocation id,NetworkDirection direction,int size,BiConsumer<FriendlyByteBuf,NetworkEvent.Context> listener){
        var accept=NetworkRegistry.acceptMissingOr("1");
        var channel=NetworkRegistry.newEventChannel(id,()->"1",accept,accept);
        channels.put(id,channel);
        channel.addListener((NetworkEvent event)->{
            var ctx=event.getSource().get();
            if(ctx.getDirection()!=direction||event.getPayload()==null)return;
            ctx.setPacketHandled(true);
            if(event.getPayload().readableBytes()==size)listener.accept(event.getPayload(),ctx);
        });
    }
    private void targeted(ServerPlayer from,int id,boolean right){
        if(from==null||from.isSpectator()||!from.isAlive()||!has(EFFECT,from.connection.connection))return;
        long now=System.nanoTime();
        if(now-cooldown.getOrDefault(from.getUUID(),now-1_000_000_000L)<200_000_000L)return;
        cooldown.put(from.getUUID(),now);
        if(!(from.serverLevel().getEntity(id) instanceof ServerPlayer to)||to==from||!to.isAlive()||to.isSpectator()||!((IForgePlayer)from).canReach(to,0.5)||!from.hasLineOfSight(to))return;
        if(blocked.contains(to.getUUID())){
            if(has(REDUCED,from.connection.connection))from.connection.send(new ClientboundCustomPayloadPacket(REDUCED,intBuffer(id)));
            return;
        }
        for(ServerPlayer receiver:from.serverLevel().players())if(receiver.distanceToSqr(to)<=48*48&&has(EFFECT,receiver.connection.connection)){
            receiver.connection.send(new ClientboundCustomPayloadPacket(EFFECT,pairBuffer(id,right)));
        }
    }
}
