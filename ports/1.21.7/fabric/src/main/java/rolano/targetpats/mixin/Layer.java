package rolano.targetpats.mixin;
import rolano.targetpats.PatClient;
import com.mojang.blaze3d.vertex.PoseStack;
import com.wildfire.main.Gender;
import com.wildfire.main.entitydata.EntityConfig;
import com.wildfire.render.*;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=GenderLayer.class,remap=false)
abstract class Layer {
    @Shadow private WildfireModelRenderer.BreastModelBox lBreast;
    @Shadow private WildfireModelRenderer.BreastModelBox rBreast;
    @Shadow protected abstract LivingEntity getEntity(HumanoidRenderState state);
    @Inject(method="renderBreast",at=@At("HEAD"))
    private void targetedPatsPart(HumanoidRenderState state,PoseStack pose,MultiBufferSource buffers,int light,int overlay,BreastSide side,CallbackInfo ci){
        if(getEntity(state) instanceof Player player&&EntityConfig.getEntity(player).getGender()==Gender.FEMALE){
            boolean right=side==BreastSide.RIGHT;
            PatClient.part(player.getUUID(),pose,right?rBreast:lBreast,right,buffers,light);
        }
    }
}
