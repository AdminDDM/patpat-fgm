package rolano.targetpats.mixin;
import rolano.targetpats.PatClient;
import com.wildfire.render.GenderRenderState;
import com.wildfire.main.entitydata.EntityConfig;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=GenderRenderState.class,remap=false)
abstract class RenderState {
    @Inject(method="<init>",at=@At("RETURN"))
    private void targetedPatsOwner(EntityConfig config,LivingEntity entity,CallbackInfo ci){
        if(entity instanceof Player p)PatClient.owners.put((GenderRenderState)(Object)this,p.getUUID());
    }
}

