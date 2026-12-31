package velrondevs.endersolutions.lib.render.buffer;

import velrondevs.endersolutions.lib.vec.Matrix4;
import velrondevs.endersolutions.lib.vec.Transformation;
import velrondevs.endersolutions.lib.vec.Vector3;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

public class TransformingVertexConsumer extends DelegatingVertexConsumer {

    private final Transformation transform;
    private final Vector3 storage = new Vector3();

    public TransformingVertexConsumer(VertexConsumer delegate, PoseStack stack) {
        this(delegate, new Matrix4(stack));
    }

    public TransformingVertexConsumer(VertexConsumer delegate, Transformation transform) {
        super(delegate);
        this.transform = transform;
    }

    @Override
    public VertexConsumer addVertex(float x, float y, float z) {
        storage.set(x, y, z);
        transform.apply(storage);
        return super.addVertex((float) storage.x, (float) storage.y, (float) storage.z);
    }

    @Override
    public VertexConsumer setNormal(float x, float y, float z) {
        storage.set(x, y, z);
        transform.applyN(storage);
        delegate.setNormal((float) storage.x, (float) storage.y, (float) storage.z);
        return this;
    }
}
