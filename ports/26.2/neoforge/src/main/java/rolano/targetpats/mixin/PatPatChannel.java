package rolano.targetpats.mixin;

import net.lopymine.patpat.packet.BasePatPatPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.registration.NetworkRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets="net.lopymine.patpat.entrypoint.impl.neoforge.loader.NeoForgeClientModLoader",remap=false)
final class PatPatChannel {
    @Unique
    private static final Identifier TARGETPATS$ORDINARY=Identifier.fromNamespaceAndPath("patpat","pat_entity_c2s_packet");

    @Inject(method="sendPacketToServer",at=@At("HEAD"),cancellable=true)
    private void skipUnavailableOrdinaryPat(BasePatPatPacket<?> packet,CallbackInfo ci){
        if(!packet.type().id().equals(TARGETPATS$ORDINARY))return;
        var connection=Minecraft.getInstance().getConnection();
        if(connection==null||!NetworkRegistry.hasChannel(connection,TARGETPATS$ORDINARY))ci.cancel();
    }
}
