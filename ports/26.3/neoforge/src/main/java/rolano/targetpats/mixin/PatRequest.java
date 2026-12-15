package rolano.targetpats.mixin;
import rolano.targetpats.PatClient;
import net.lopymine.patpat.client.manager.PatPatClientManager;
import net.lopymine.patpat.client.config.PatPatClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.game.ServerboundPunchPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=PatPatClientManager.class,remap=false)
abstract class PatRequest {
    @Inject(method="requestPat",at=@At(value="INVOKE",target="Lnet/lopymine/patpat/client/render/PatPatClientRenderer;registerClientPacket(Lnet/lopymine/patpat/client/render/PatPatClientRenderer$PacketPat;)V"),cancellable=true)
    private static void targetedPatsRequest(CallbackInfo ci){
        if(PatPatClientManager.getPatEntityFromHitResult() instanceof Player p&&PatClient.tryPat(p)){
            var client=Minecraft.getInstance();
            var player=client.player;
            var visuals=PatPatClientConfig.getInstance().getVisualConfig();
            if(player!=null){
                if(visuals.isClientSwingHandEnabled())player.swing(InteractionHand.MAIN_HAND,SwingAnimation.DEFAULT,false);
                if(visuals.isServerSwingHandEnabled()&&!player.isSpectator())
                    player.connection.send(ServerboundPunchPacket.INSTANCE);
            }
            PatPatClientManager.setPatCooldown(4);
            var use=client.options.keyUse;
            use.setDown(false);
            while(use.consumeClick()){}
            ci.cancel();
        }
    }
}

