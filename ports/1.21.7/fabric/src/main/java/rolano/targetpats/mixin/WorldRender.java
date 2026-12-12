package rolano.targetpats.mixin;
import java.util.List;
import rolano.targetpats.PatClient;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.*;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(LevelRenderer.class)
abstract class WorldRender {
    @Inject(method="renderEntities",at=@At("HEAD"))
    private void targetedPatsBegin(PoseStack pose,MultiBufferSource.BufferSource buffers,Camera camera,DeltaTracker tick,List<Entity> entities,CallbackInfo ci){PatClient.begin(camera);}
    @Inject(method="renderEntities",at=@At("RETURN"))
    private void targetedPatsEnd(PoseStack pose,MultiBufferSource.BufferSource buffers,Camera camera,DeltaTracker tick,List<Entity> entities,CallbackInfo ci){PatClient.end();}
}
