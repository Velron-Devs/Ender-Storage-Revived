package velrondevs.enderstorage.client.render.item;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import velrondevs.codechickenlib.model.PerspectiveModelState;
import velrondevs.codechickenlib.render.item.IItemRenderer;
import velrondevs.codechickenlib.util.TransformUtils;
import velrondevs.enderstorage.api.Frequency;
import velrondevs.enderstorage.client.render.GeoSink;
import velrondevs.enderstorage.client.render.tile.RenderTileEnderChest;

/**
 * Created by covers1624 on 4/27/2016.
 */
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
