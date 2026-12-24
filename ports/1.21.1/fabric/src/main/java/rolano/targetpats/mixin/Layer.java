package rolano.targetpats.mixin;
import rolano.targetpats.PatClient;
import com.mojang.blaze3d.vertex.PoseStack;
import com.wildfire.main.Gender;
import com.wildfire.main.entitydata.EntityConfig;
import com.wildfire.render.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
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
    @Inject(method="renderBreast",at=@At("HEAD"))
    private void targetedPatsPart(LivingEntity entity,PoseStack pose,MultiBufferSource buffers,int light,int overlay,BreastSide side,CallbackInfo ci){
        if(!(entity instanceof Player player) || Minecraft.getInstance().player==null || player.isInvisibleTo(Minecraft.getInstance().player))return;
        var configuration=EntityConfig.getEntity(player);
        if(configuration!=null&&configuration.getGender()==Gender.FEMALE){
            boolean right=side==BreastSide.RIGHT;
            PatClient.part(player.getUUID(),pose,right?rBreast:lBreast,right,buffers,light);
        }
    }
}
