package rolano.targetpats.mixin;
import rolano.targetpats.PatClient;
import com.mojang.blaze3d.vertex.PoseStack;
import com.wildfire.client.render.*;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=GenderLayer.class,remap=false)
abstract class Layer {
    @Shadow private WildfireModelRenderer.BreastModelBox lBreast;
    @Shadow private WildfireModelRenderer.BreastModelBox rBreast;
    @Inject(method="renderBreast",at=@At("HEAD"))
    private void targetedPatsPart(HumanoidRenderState state,GenderRenderState gender,PoseStack pose,SubmitNodeCollector nodes,int light,int overlay,BreastSide side,CallbackInfo ci){
        boolean right=side==BreastSide.RIGHT;
        PatClient.part(gender,pose,right?rBreast:lBreast,right,nodes,light);
    }
}

