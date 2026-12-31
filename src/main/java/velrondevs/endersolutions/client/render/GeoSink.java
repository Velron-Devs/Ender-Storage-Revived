package velrondevs.endersolutions.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;

public interface GeoSink {

    void draw(RenderType type, Geo geo);

    @FunctionalInterface
    interface Geo {

        void render(PoseStack.Pose pose, VertexConsumer buffer);
    }

    static GeoSink immediate(PoseStack stack, MultiBufferSource source) {
        return (type, geo) -> geo.render(stack.last(), source.getBuffer(type));
    }

    static GeoSink deferred(PoseStack stack, SubmitNodeCollector collector) {
        return (type, geo) -> collector.submitCustomGeometry(stack, type, geo::render);
    }
}
