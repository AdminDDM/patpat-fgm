package rolano.targetpats.mixin;
import rolano.targetpats.PatClient;
import com.mojang.blaze3d.vertex.PoseStack;
import com.wildfire.render.GenderLayer;
import com.wildfire.render.WildfireModelRenderer;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=GenderLayer.class,remap=false)
abstract class Layer {
    @Shadow private WildfireModelRenderer.BreastModelBox lBreast;
    @Shadow private WildfireModelRenderer.BreastModelBox rBreast;
    @Inject(method="renderBreast",at=@At("HEAD"))
    private void targetedPatsPart(AbstractClientPlayer player,ItemStack item,PoseStack pose,MultiBufferSource buffers,RenderType type,int light,int overlay,float alpha,boolean left,CallbackInfo ci){
        if(type!=null&&alpha>0)PatClient.part(player.getUUID(),pose,left?lBreast:rBreast,!left,buffers,light);
    }
}
