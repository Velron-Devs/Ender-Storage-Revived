package velrondevs.enderstorage.client.render.item;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import velrondevs.codechickenlib.math.MathHelper;
import velrondevs.codechickenlib.model.PerspectiveModelState;
import velrondevs.codechickenlib.render.item.IItemRenderer;
import velrondevs.codechickenlib.util.TransformUtils;
import velrondevs.enderstorage.api.Frequency;
import velrondevs.enderstorage.client.render.GeoSink;
import velrondevs.enderstorage.client.render.tile.RenderTileEnderTank;
import velrondevs.enderstorage.network.TankSynchroniser;

/**
 * Created by covers1624 on 4/27/2016.
 */
public class EnderTankItemRender implements IItemRenderer {

    @Override
    public void renderItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack, MultiBufferSource source, int packedLight, int packedOverlay) {
        Frequency freq = Frequency.readFromStack(stack);
        FluidStack fluid = TankSynchroniser.getClientLiquid(freq);
        GeoSink sink = GeoSink.immediate(poseStack, source);
        RenderTileEnderTank.renderTank(sink, packedLight, packedOverlay, 2, (float) (MathHelper.torad * 90F), freq, 0);
        RenderTileEnderTank.renderFluid(sink, packedLight, packedOverlay, fluid);
    }

    @Override
    public PerspectiveModelState getModelState() {
        return TransformUtils.DEFAULT_BLOCK;
    }
}
