package velrondevs.enderstorage.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;
import net.neoforged.neoforge.fluids.FluidStack;
import velrondevs.codechickenlib.fluid.FluidUtils;
import velrondevs.codechickenlib.math.MathHelper;
import velrondevs.codechickenlib.render.RenderUtils;
import velrondevs.codechickenlib.util.ClientUtils;
import velrondevs.enderstorage.api.Frequency;
import velrondevs.enderstorage.client.render.GeoSink;
import velrondevs.enderstorage.client.render.tile.RenderTileEnderTank;

import java.util.Arrays;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Created by covers1624 on 15/12/2016.
 */
public class TankLayerRenderer extends RenderLayer<AvatarRenderState, PlayerModel> {

    private static final String[] UUID_STRINGS = {
            "c85f3fd3-1754-45ec-ab3d-a33d6312dfef",
            "c501d550-7e3c-463e-8a95-256f86d9a47d",
            "cf3e2c7e-d703-48e0-808e-f139bf26ff9d",
            "44ba40ef-fd8a-446f-834b-5aea42119c92"
    };
    private static final Set<UUID> UUIDS = Arrays.stream(UUID_STRINGS)
            .map(UUID::fromString)
            .collect(Collectors.toSet());
    private static final Frequency BLANK = new Frequency();

    public TankLayerRenderer(RenderLayerParent<AvatarRenderState, PlayerModel> parent) {
        super(parent);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, AvatarRenderState state, float yRot, float xRot) {
        var level = Minecraft.getInstance().level;
        Entity entity = level != null ? level.getEntity(state.id) : null;
        if (entity == null || !UUIDS.contains(entity.getUUID())) return;

        poseStack.pushPose();
        poseStack.mulPose(Axis.XP.rotationDegrees(180));
        poseStack.scale(0.5F, 0.5F, 0.5F);
        if (state.isCrouching) {
            poseStack.translate(0, -0.5, 0);
        }
        if (state.hasPose(Pose.FALL_FLYING)) {
            xRot = -45;
        }
        poseStack.mulPose(Axis.YN.rotationDegrees(yRot));
        poseStack.mulPose(Axis.XP.rotationDegrees(xRot));
        poseStack.translate(-0.5, 1, -0.5);

        GeoSink sink = GeoSink.deferred(poseStack, collector);
        RenderTileEnderTank.renderTank(sink, lightCoords, OverlayTexture.NO_OVERLAY, 0, (float) (MathHelper.torad * 90F), BLANK, 0);

        FluidStack stack = FluidUtils.water();
        float bob = 0.45F + RenderUtils.getPearlBob(ClientUtils.getRenderTime()) * 2;
        stack.setAmount((int) MathHelper.map(bob, 0.2, 0.6, 1000, 14000));
        poseStack.translate(-0.5, 0, -0.5);
        RenderTileEnderTank.renderFluid(sink, lightCoords, OverlayTexture.NO_OVERLAY, stack);
        poseStack.popPose();
    }
}
