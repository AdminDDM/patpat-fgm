package rolano.targetpats.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import rolano.targetpats.PatClient;

@Mixin(LevelRenderer.class)
abstract class WorldRender {
    @Inject(method={"renderLevel","method_22710"},remap=false,at=@At("HEAD"))
    private void targetedPatsBegin(DeltaTracker tick, boolean outline, Camera camera, GameRenderer game,
                                   LightTexture light, Matrix4f view, Matrix4f projection, CallbackInfo ci) {
        PatClient.begin(camera);
    }
    @Inject(method={"renderLevel","method_22710"},remap=false,at=@At("RETURN"))
    private void targetedPatsEnd(CallbackInfo ci){PatClient.end();}
}
