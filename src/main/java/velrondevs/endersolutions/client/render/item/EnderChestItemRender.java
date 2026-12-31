package velrondevs.endersolutions.client.render.item;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import velrondevs.endersolutions.lib.model.PerspectiveModelState;
import velrondevs.endersolutions.lib.render.item.IItemRenderer;
import velrondevs.endersolutions.lib.util.TransformUtils;
import velrondevs.endersolutions.api.Frequency;
import velrondevs.endersolutions.client.render.GeoSink;
import velrondevs.endersolutions.client.render.tile.RenderTileEnderChest;

public class EnderChestItemRender implements IItemRenderer {

    private final RenderTileEnderChest tileRender = new RenderTileEnderChest(null);

    @Override
    public void renderItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack, MultiBufferSource source, int packedLight, int packedOverlay) {
        Frequency freq = Frequency.readFromStack(stack);
        tileRender.renderChest(GeoSink.immediate(poseStack, source), packedLight, packedOverlay, 2, freq, 0, 0);
    }

    @Override
    public PerspectiveModelState getModelState() {
        return TransformUtils.DEFAULT_BLOCK;
    }
}
