package rolano.targetpats;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Vector3f;

final class SidePatHand {
    private static final ResourceLocation TEXTURE = new ResourceLocation("patpat", "textures/default/patpat.png");
    private static final float SIZE = 0.39f;
    private static final int FRAMES = 5;
    // The atlas frames have transparent padding after the fingertips.
    private static final float[] TIP_X = {0.88f, 0.95f, 0.93f, 0.91f, 0.86f};
    private static final float[] TIP_Y = {0.34f, 0.45f, 0.46f, 0.46f, 0.43f};

    private SidePatHand() {}

    static void submit(PoseStack pose, MultiBufferSource buffers, int light, float frontZ, 
                       Vector3f contact, boolean right, double progress) {
        int frame = Math.min(FRAMES - 1, (int) (progress * FRAMES));
        float dir = right ? -1 : 1;
        float retract = (float) Math.pow(Math.cos(Math.PI * progress), 2) * 0.085f;
        float tx = contact.x - dir * retract;
        float ty = contact.y;
        float tz = frontZ - 0.028f;
        float u0 = frame / (float) FRAMES;
        float u1 = (frame + 1) / (float) FRAMES;
        float x0 = tx - dir * TIP_X[frame] * SIZE;
        float x1 = x0 + dir * SIZE;
        float y0 = ty - TIP_Y[frame] * SIZE;
        float y1 = y0 + SIZE;
        var matrix = pose.last();
        var out = buffers.getBuffer(RenderType.entityTranslucent(TEXTURE));
            // Keep the winding consistent for both hands; texture flips independently.
            if (right) {
                vertex(out, matrix, x1, y0, tz, u1, 0, light);
                vertex(out, matrix, x1, y1, tz, u1, 1, light);
                vertex(out, matrix, x0, y1, tz, u0, 1, light);
                vertex(out, matrix, x0, y0, tz, u0, 0, light);
            } else {
                vertex(out, matrix, x0, y0, tz, u0, 0, light);
                vertex(out, matrix, x0, y1, tz, u0, 1, light);
                vertex(out, matrix, x1, y1, tz, u1, 1, light);
                vertex(out, matrix, x1, y0, tz, u1, 0, light);
            }
    }

    private static void vertex(VertexConsumer out, PoseStack.Pose matrix, float x, float y, float z,
                               float u, float v, int light) {
        out.vertex(matrix.pose(), x, y, z).color(255,255,255,255).uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(matrix.normal(), 0, 0, -1).endVertex();
    }
}
