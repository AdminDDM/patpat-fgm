package rolano.targetpats.mixin;

import java.util.Set;
import com.wildfire.common.networking.packets.hello.ClientboundSyncHelloPacket;
import com.wildfire.common.networking.packets.hello.ServerboundSyncHelloPacket;
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.neoforged.neoforge.common.extensions.ICommonPacketListener;
import net.neoforged.neoforge.network.connection.ConnectionType;
import net.neoforged.neoforge.network.registration.NetworkRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientCommonPacketListenerImpl.class)
final class PaperHello {
    @Inject(method="handleCustomPayload(Lnet/minecraft/network/protocol/common/ClientboundCustomPayloadPacket;)V",at=@At("HEAD"))
    private void allowHelloReply(ClientboundCustomPayloadPacket packet,CallbackInfo ci){
        if(!(packet.payload() instanceof ClientboundSyncHelloPacket hello)||!hello.version().contains(2))return;
        var listener=(ICommonPacketListener)(Object)this;
        if(listener.protocol()!=ConnectionProtocol.CONFIGURATION
                || listener.getConnectionType()!=ConnectionType.OTHER)return;
        var id=ServerboundSyncHelloPacket.TYPE.id();
        if(!NetworkRegistry.hasChannel(listener,id)){
            NetworkRegistry.onMinecraftRegister(listener.getConnection(),Set.of(id));
        }
    }
}
