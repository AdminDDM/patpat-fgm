package rolano.targetpats.mixin;
import rolano.targetpats.PatClient;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.*;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(LevelRenderer.class)
abstract class WorldRender {
    @Inject(method={"renderLevel","method_22710"},remap=false,at=@At("HEAD"))
    private void targetedPatsBegin(PoseStack pose,float partial,long time,boolean outline,Camera camera,GameRenderer game,LightTexture light,Matrix4f projection,CallbackInfo ci){PatClient.begin(pose,camera);}
    @Inject(method={"renderLevel","method_22710"},remap=false,at=@At("RETURN"))
    private void targetedPatsEnd(PoseStack pose,float partial,long time,boolean outline,Camera camera,GameRenderer game,LightTexture light,Matrix4f projection,CallbackInfo ci){PatClient.end();}
}
