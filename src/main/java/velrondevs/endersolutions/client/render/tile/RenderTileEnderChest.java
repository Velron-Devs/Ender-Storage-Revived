package velrondevs.endersolutions.client.render.tile;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.jspecify.annotations.Nullable;
import velrondevs.endersolutions.lib.colour.EnumColour;
import velrondevs.endersolutions.lib.math.MathHelper;
import velrondevs.endersolutions.lib.render.CCModelLibrary;
import velrondevs.endersolutions.lib.render.CCRenderState;
import velrondevs.endersolutions.lib.render.RenderUtils;
import velrondevs.endersolutions.lib.util.ClientUtils;
import velrondevs.endersolutions.lib.vec.Matrix4;
import velrondevs.endersolutions.lib.vec.Rotation;
import velrondevs.endersolutions.lib.vec.Vector3;
import velrondevs.endersolutions.lib.vec.uv.UVTranslation;
import velrondevs.endersolutions.api.Frequency;
import velrondevs.endersolutions.block.BlockEnderChest;
import velrondevs.endersolutions.client.model.ButtonModelLibrary;
import velrondevs.endersolutions.client.render.GeoSink;
import velrondevs.endersolutions.client.render.RenderCustomEndPortal;
import velrondevs.endersolutions.tile.TileEnderChest;

import static velrondevs.endersolutions.EnderStorage.MOD_ID;

public class RenderTileEnderChest implements BlockEntityRenderer<TileEnderChest, RenderTileEnderChest.State> {

    private static final RenderType chestType = RenderTypes.entityCutout(Identifier.fromNamespaceAndPath(MOD_ID, "textures/enderchest.png"));
    private static final RenderType buttonType = RenderTypes.entitySolid(Identifier.fromNamespaceAndPath(MOD_ID, "textures/buttons.png"));
    private static final RenderType pearlType = CCModelLibrary.getIcos4RenderType(Identifier.fromNamespaceAndPath(MOD_ID, "textures/hedronmap.png"));
    private static final RenderCustomEndPortal renderEndPortal = new RenderCustomEndPortal(0.626, 0.188, 0.812, 0.188, 0.812);

    private final ModelPart bottom;
    private final ModelPart lid;
    private final ModelPart lock;
    private final ModelPart diamondLock;

    public RenderTileEnderChest(BlockEntityRendererProvider.@Nullable Context context) {
        ModelPart chestRoot = createChestLayer().bakeRoot();
        bottom = chestRoot.getChild("bottom");
        lid = chestRoot.getChild("lid");
        lock = chestRoot.getChild("lock");
        diamondLock = chestRoot.getChild("diamond_lock");
    }

    public static LayerDefinition createChestLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("bottom", CubeListBuilder.create().texOffs(0, 19).addBox(0.0F, 0.0F, 0.0F, 14, 10, 14), PartPose.offset(1.0F, 6F, 1.0F));
        root.addOrReplaceChild("lid", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, -5F, -14F, 14, 5, 14), PartPose.offset(1.0F, 7F, 15F));
        root.addOrReplaceChild("lock", CubeListBuilder.create().texOffs(0, 0).addBox(-1F, -2F, -15F, 2, 4, 1), PartPose.offset(8F, 7F, 15F));
        root.addOrReplaceChild("diamond_lock", CubeListBuilder.create().texOffs(0, 5).addBox(-1F, -2F, -15F, 2, 4, 1), PartPose.offset(8F, 7F, 15F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(TileEnderChest enderChest, State state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderState.extractBase(enderChest, state, breakProgress);
        state.rotation = enderChest.rotation;
        state.freq = enderChest.getFrequency();
        state.lidAngle = (float) enderChest.getRadianLidAngle(partialTicks);
        state.pearlOffset = RenderUtils.getTimeOffset(enderChest.getBlockPos());
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        renderChest(GeoSink.deferred(poseStack, collector), state.lightCoords, OverlayTexture.NO_OVERLAY, state.rotation, state.freq, state.lidAngle, state.pearlOffset);
    }

    public void renderChest(GeoSink sink, int light, int overlay, int rotation, Frequency freq, float lidAngle, int pearlOffset) {
        if (lidAngle != 0) {
            renderEndPortal.render(sink);
        }

        sink.draw(chestType, (pose, cons) -> {
            PoseStack pStack = new PoseStack();
            pStack.last().set(pose);
            pStack.translate(0, 1.0, 1.0);
            pStack.scale(1.0F, -1.0F, -1.0F);
            pStack.translate(0.5, 0.5, 0.5);
            pStack.mulPose(new Quaternionf().rotateXYZ(0, (float) (rotation * 90F * MathHelper.torad), 0));
            pStack.translate(-0.5, -0.5, -0.5);
            lid.xRot = lidAngle;
            lock.xRot = lidAngle;
            diamondLock.xRot = lidAngle;
            lid.render(pStack, cons, light, overlay);
            bottom.render(pStack, cons, light, overlay);
            if (freq.hasOwner()) {
                diamondLock.render(pStack, cons, light, overlay);
            } else {
                lock.render(pStack, cons, light, overlay);
            }
        });

        sink.draw(buttonType, (pose, cons) -> {
            CCRenderState ccrs = CCRenderState.instance();
            ccrs.reset();
            ccrs.brightness = light;
            ccrs.overlay = overlay;
            ccrs.bind(cons, buttonType.format());

            Matrix4 mat = new Matrix4(pose.pose());
            mat.translate(0.5, 0, 0.5);
            Matrix4 buttonCommon = mat.copy();
            buttonCommon.rotate((-90 * (rotation)) * MathHelper.torad, Vector3.Y_POS);
            buttonCommon.apply(new Rotation(lidAngle, 1, 0, 0).at(new Vector3(-8 / 16D, 9D / 16D, -7 / 16D)));

            EnumColour[] colours = freq.toArray();
            for (int i = 0; i < 3; i++) {
                Matrix4 buttonMat = buttonCommon.copy();
                buttonMat.apply(BlockEnderChest.buttonT[i]);
                ButtonModelLibrary.button.render(ccrs, buttonMat, new UVTranslation(0.25 * (colours[i].getWoolMeta() % 4), 0.25 * (colours[i].getWoolMeta() / 4)));
            }
            ccrs.reset();
        });

        if (lidAngle != 0) {
            sink.draw(pearlType, (pose, cons) -> {
                CCRenderState ccrs = CCRenderState.instance();
                ccrs.reset();
                ccrs.overlay = overlay;
                ccrs.brightness = 15728880;
                ccrs.bind(cons, pearlType.format());

                Matrix4 mat = new Matrix4(pose.pose());
                mat.translate(0.5, 0, 0.5);
                double time = ClientUtils.getRenderTime() + pearlOffset;
                Matrix4 pearlMat = RenderUtils.getMatrix(mat.copy(), new Vector3(0, 0.2 + lidAngle * -0.5 + RenderUtils.getPearlBob(time), 0), new Rotation(time / 3, new Vector3(0, 1, 0)), 0.04);
                CCModelLibrary.icosahedron4.render(ccrs, pearlMat);
                ccrs.reset();
            });
        }
    }

    public static class State extends BlockEntityRenderState {

        public int rotation;
        public Frequency freq = new Frequency();
        public float lidAngle;
        public int pearlOffset;
    }
}
