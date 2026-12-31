package velrondevs.endersolutions.lib.render.pipeline.attribute;

import velrondevs.endersolutions.lib.render.CCRenderState;
import velrondevs.endersolutions.lib.render.lighting.LC;
import velrondevs.endersolutions.lib.render.pipeline.VertexAttribute;
import velrondevs.endersolutions.lib.vec.Transformation;
import velrondevs.endersolutions.lib.vec.Vector3;
import org.jetbrains.annotations.Nullable;

public class LightCoordAttribute extends VertexAttribute<LC[]> {

    public static final AttributeKey<LC[]> attributeKey = AttributeKey.create("light_coord", LC[]::new);

    private final Vector3 vec = new Vector3();

    private LC @Nullable [] lcRef;

    public LightCoordAttribute() {
        super(attributeKey);
    }

    @Override
    public boolean load(CCRenderState ccrs) {
        assert ccrs.model != null;

        lcRef = ccrs.model.getAttribute(attributeKey);
        if (ccrs.model.hasAttribute(attributeKey)) {
            return lcRef != null;
        }

        ccrs.pipeline.addDependency(ccrs.sideAttrib);
        ccrs.pipeline.addRequirement(Transformation.operationIndex);
        return true;
    }

    @Override
    public void operate(CCRenderState ccrs) {
        if (lcRef != null) {
            ccrs.lc.set(lcRef[ccrs.vertexIndex]);
        } else {
            ccrs.lc.compute(vec.set(ccrs.vert.vec), ccrs.side);
        }
    }
}
