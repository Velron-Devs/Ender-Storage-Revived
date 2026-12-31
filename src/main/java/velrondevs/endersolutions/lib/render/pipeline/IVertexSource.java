package velrondevs.endersolutions.lib.render.pipeline;

import velrondevs.endersolutions.lib.render.CCRenderState;
import velrondevs.endersolutions.lib.render.pipeline.attribute.AttributeKey;
import velrondevs.endersolutions.lib.vec.Vertex5;
import org.jetbrains.annotations.Nullable;

public interface IVertexSource {

    Vertex5[] getVertices();

    default int getVertexCount() {
        return getVertices().length;
    }

    @Nullable
    <T> T getAttribute(AttributeKey<T> attr);

    boolean hasAttribute(AttributeKey<?> attr);

    void prepareVertex(CCRenderState ccrs);
}
