package velrondevs.endersolutions.client.render.item;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import velrondevs.endersolutions.lib.math.MathHelper;
import velrondevs.endersolutions.lib.model.PerspectiveModelState;
import velrondevs.endersolutions.lib.render.item.IItemRenderer;
import velrondevs.endersolutions.lib.util.TransformUtils;
import velrondevs.endersolutions.api.Frequency;
import velrondevs.endersolutions.client.render.GeoSink;
import velrondevs.endersolutions.client.render.tile.RenderTileEnderTank;
import velrondevs.endersolutions.network.TankSynchroniser;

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
