package rolano.targetpats.mixin;
import rolano.targetpats.PatClient;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(LevelRenderer.class)
abstract class WorldRender {
    @Inject(method="submitEntities",at=@At("HEAD"))
    private void targetedPatsBegin(PoseStack pose,LevelRenderState state,SubmitNodeCollector nodes,CallbackInfo ci){PatClient.begin(state);}
    @Inject(method="submitEntities",at=@At("RETURN"))
    private void targetedPatsEnd(PoseStack pose,LevelRenderState state,SubmitNodeCollector nodes,CallbackInfo ci){PatClient.end();}
}

