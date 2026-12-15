package rolano.targetpats.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.wildfire.main.Gender;
import com.wildfire.main.entitydata.EntityConfig;
import com.wildfire.render.GenderLayer;
import com.wildfire.render.WildfireModelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import rolano.targetpats.PatClient;

@Mixin(value=GenderLayer.class,remap=false)
abstract class Layer {
    @Shadow private WildfireModelRenderer.BreastModelBox lBreast;
    @Shadow private WildfireModelRenderer.BreastModelBox rBreast;

    @Inject(method="renderBreast",at=@At("HEAD"))
    private void targetedPatsPart(LivingEntity entity, ItemStack armor, PoseStack pose, MultiBufferSource buffers,
                                  RenderType skin, int light, int overlay, float alpha, boolean left,
                                  boolean jacket, CallbackInfo ci){
        if(!(entity instanceof Player player))return;
        var configuration=EntityConfig.getEntity(player);
        if(configuration!=null&&configuration.getGender()==Gender.FEMALE)
            PatClient.part(player.getUUID(),pose,left?lBreast:rBreast,!left,buffers,light);
    }
}
