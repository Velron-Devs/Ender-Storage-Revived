package velrondevs.endersolutions.lib.raytracer;

import com.google.common.collect.ImmutableSet;
import it.unimi.dsi.fastutil.doubles.DoubleList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import static velrondevs.endersolutions.lib.quack.util.SneakyUtils.unsafeCast;

public class MultiIndexedVoxelShape extends VoxelShape {

    private final VoxelShape merged;
    private final ImmutableSet<IndexedVoxelShape> shapes;

    public MultiIndexedVoxelShape(ImmutableSet<IndexedVoxelShape> shapes) {
        this(VoxelShapeCache.merge(unsafeCast(shapes)), shapes);
    }

    public MultiIndexedVoxelShape(VoxelShape merged, ImmutableSet<IndexedVoxelShape> shapes) {
        super(merged.shape);
        this.merged = merged;
        this.shapes = shapes;
    }

    @Override
    public DoubleList getCoords(Direction.Axis axis) {
        return merged.getCoords(axis);
    }

    @Nullable
    @Override
    public VoxelShapeBlockHitResult clip(Vec3 start, Vec3 end, BlockPos pos) {
        VoxelShapeBlockHitResult closest = null;
        double dist = Double.MAX_VALUE;
        for (IndexedVoxelShape shape : shapes) {
            VoxelShapeBlockHitResult hit = shape.clip(start, end, pos);
            if (hit != null && dist >= hit.dist) {
                closest = hit;
                dist = hit.dist;
            }
        }

        return closest;
    }
}
