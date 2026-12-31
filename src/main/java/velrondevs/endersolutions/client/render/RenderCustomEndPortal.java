package velrondevs.endersolutions.client.render;

import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Matrix4f;
import velrondevs.endersolutions.lib.util.ClientUtils;
import velrondevs.endersolutions.client.Shaders;

public class RenderCustomEndPortal {

    private final float surfaceY;
    private final float surfaceX1;
    private final float surfaceX2;
    private final float surfaceZ1;
    private final float surfaceZ2;

    public RenderCustomEndPortal(double y, double x1, double x2, double z1, double z2) {
        surfaceY = (float) y;
        surfaceX1 = (float) x1;
        surfaceX2 = (float) x2;
        surfaceZ1 = (float) z1;
        surfaceZ2 = (float) z2;
    }

    public void render(GeoSink sink) {
        sink.draw(Shaders.STARFIELD_TYPE, (pose, cons) -> {
            Matrix4f mat = pose.pose();
            float time = (float) ClientUtils.getRenderTime();
            vertex(cons, mat, surfaceX1, surfaceZ1, time);
            vertex(cons, mat, surfaceX1, surfaceZ2, time);
            vertex(cons, mat, surfaceX2, surfaceZ2, time);
            vertex(cons, mat, surfaceX2, surfaceZ1, time);
        });
    }

    private void vertex(VertexConsumer cons, Matrix4f mat, float x, float z, float time) {
        cons.addVertex(mat, x, surfaceY, z).setUv(time, 0F);
    }
}
