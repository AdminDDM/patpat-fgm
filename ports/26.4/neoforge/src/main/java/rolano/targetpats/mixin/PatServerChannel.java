package rolano.targetpats.mixin;

import net.lopymine.patpat.entrypoint.impl.neoforge.loader.NeoForgeClientModLoader;
import net.lopymine.patpat.packet.BasePatPatPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.registration.NetworkRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=NeoForgeClientModLoader.class,remap=false)
final class PatServerChannel {
    @Inject(method="sendPacketToServer",at=@At("HEAD"),cancellable=true)
    private void skipUnsupportedOrdinaryPat(BasePatPatPacket<?> packet,CallbackInfo ci){
        var id=packet.type().id();
        if(!id.equals(Identifier.fromNamespaceAndPath("patpat","pat_entity_c2s_packet")))return;
        var connection=Minecraft.getInstance().getConnection();
        if(connection==null||!NetworkRegistry.hasChannel(connection,id))ci.cancel();
    }
}
