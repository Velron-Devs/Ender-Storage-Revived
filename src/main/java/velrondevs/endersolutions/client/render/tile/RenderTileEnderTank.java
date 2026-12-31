package velrondevs.endersolutions.client.render.tile;

import com.mojang.blaze3d.vertex.PoseStack;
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
import net.neoforged.neoforge.fluids.FluidStack;
import org.jspecify.annotations.Nullable;
import velrondevs.endersolutions.lib.colour.EnumColour;
import velrondevs.endersolutions.lib.fluid.FluidUtils;
import velrondevs.endersolutions.lib.math.MathHelper;
import velrondevs.endersolutions.lib.render.CCModel;
import velrondevs.endersolutions.lib.render.CCModelLibrary;
import velrondevs.endersolutions.lib.render.CCRenderState;
import velrondevs.endersolutions.lib.render.RenderUtils;
import velrondevs.endersolutions.lib.render.model.OBJParser;
import velrondevs.endersolutions.lib.util.ClientUtils;
import velrondevs.endersolutions.lib.vec.Cuboid6;
import velrondevs.endersolutions.lib.vec.Matrix4;
import velrondevs.endersolutions.lib.vec.Rotation;
import velrondevs.endersolutions.lib.vec.Transformation;
import velrondevs.endersolutions.lib.vec.Translation;
import velrondevs.endersolutions.lib.vec.Vector3;
import velrondevs.endersolutions.lib.vec.uv.UVTranslation;
import velrondevs.endersolutions.api.Frequency;
import velrondevs.endersolutions.block.BlockEnderTank;
import velrondevs.endersolutions.client.model.ButtonModelLibrary;
import velrondevs.endersolutions.client.render.GeoSink;
import velrondevs.endersolutions.client.render.RenderCustomEndPortal;
import velrondevs.endersolutions.tile.TileEnderTank;

import java.util.Map;

import static velrondevs.endersolutions.EnderStorage.MOD_ID;

public class RenderTileEnderTank implements BlockEntityRenderer<TileEnderTank, RenderTileEnderTank.State> {

    private static final RenderType baseType = RenderTypes.entityCutout(Identifier.fromNamespaceAndPath(MOD_ID, "textures/endertank.png"));
    private static final RenderType buttonType = RenderTypes.entitySolid(Identifier.fromNamespaceAndPath(MOD_ID, "textures/buttons.png"));
    private static final RenderType pearlType = CCModelLibrary.getIcos4RenderType(Identifier.fromNamespaceAndPath(MOD_ID, "textures/hedronmap.png"));

    public static final CCModel tankModel;
    public static final CCModel valveModel;
    public static final CCModel[] buttons;
    public static final RenderCustomEndPortal renderEndPortal = new RenderCustomEndPortal(0.1205, 0.24, 0.76, 0.24, 0.76);

    static {
        Map<String, CCModel> models = new OBJParser(Identifier.fromNamespaceAndPath(MOD_ID, "models/endertank.obj"))
                .quads()
                .swapYZ()
                .parse();
        Transformation fix = new Translation(-0.0099 - 0.5, 0, -0.0027 - 0.5);
        valveModel = models.remove("Valve").apply(fix).computeNormals();
        tankModel = CCModel.combine(models.values()).apply(fix).computeNormals().shrinkUVs(0.004);

        buttons = new CCModel[3];
        for (int i = 0; i < 3; i++) {
            buttons[i] = ButtonModelLibrary.button.copy().apply(BlockEnderTank.buttonT[i].with(new Translation(-0.5, 0, -0.5)));
        }
    }

    public RenderTileEnderTank(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(TileEnderTank enderTank, State state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderState.extractBase(enderTank, state, breakProgress);
        state.rotation = enderTank.rotation;
        state.valveRot = (float) MathHelper.interpolate(enderTank.pressure_state.b_rotate, enderTank.pressure_state.a_rotate, partialTicks) * 0.01745F;
        state.freq = enderTank.getFrequency();
        state.pearlOffset = RenderUtils.getTimeOffset(enderTank.getBlockPos());
        state.fluid = enderTank.liquid_state.c_liquid.copy();
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        GeoSink sink = GeoSink.deferred(poseStack, collector);
        renderTank(sink, state.lightCoords, OverlayTexture.NO_OVERLAY, state.rotation, state.valveRot, state.freq, state.pearlOffset);
        renderFluid(sink, state.lightCoords, OverlayTexture.NO_OVERLAY, state.fluid);
    }

    public static void renderTank(GeoSink sink, int light, int overlay, int rotation, float valveRot, Frequency freq, int pearlOffset) {
        renderEndPortal.render(sink);

        sink.draw(baseType, (pose, cons) -> {
            CCRenderState ccrs = CCRenderState.instance();
            ccrs.reset();
            ccrs.brightness = light;
            ccrs.overlay = overlay;
            ccrs.bind(cons, baseType.format());

            Matrix4 mat = tankMatrix(pose, rotation);
            tankModel.render(ccrs, mat);
            Matrix4 valveMat = mat.copy().apply(new Rotation(valveRot, Vector3.Z_POS).at(new Vector3(0, 0.4165, 0)));
            valveModel.render(ccrs, valveMat, new UVTranslation(0, freq.hasOwner() ? 13 / 64D : 0));
            ccrs.reset();
        });

        sink.draw(buttonType, (pose, cons) -> {
            CCRenderState ccrs = CCRenderState.instance();
            ccrs.reset();
            ccrs.brightness = light;
            ccrs.overlay = overlay;
            ccrs.bind(cons, buttonType.format());

            Matrix4 mat = tankMatrix(pose, rotation);
            EnumColour[] colours = freq.toArray();
            for (int i = 0; i < 3; i++) {
                buttons[i].render(ccrs, mat, new UVTranslation(0.25 * (colours[i].getWoolMeta() % 4), 0.25 * (colours[i].getWoolMeta() / 4)));
            }
            ccrs.reset();
        });

        sink.draw(pearlType, (pose, cons) -> {
            CCRenderState ccrs = CCRenderState.instance();
            ccrs.reset();
            ccrs.brightness = 15728880;
            ccrs.overlay = overlay;
            ccrs.bind(cons, pearlType.format());

            Matrix4 mat = tankMatrix(pose, rotation);
            double time = ClientUtils.getRenderTime() + pearlOffset;
            Matrix4 pearlMat = RenderUtils.getMatrix(mat.copy(), new Vector3(0, 0.45 + RenderUtils.getPearlBob(time) * 2, 0), new Rotation(time / 3, Vector3.Y_POS), 0.04);
            CCModelLibrary.icosahedron4.render(ccrs, pearlMat);
            ccrs.reset();
        });
    }

    private static Matrix4 tankMatrix(PoseStack.Pose pose, int rotation) {
        Matrix4 mat = new Matrix4(pose.pose());
        mat.translate(0.5, 0, 0.5);
        mat.rotate((-90 * (rotation + 2)) * MathHelper.torad, Vector3.Y_POS);
        return mat;
    }

    public static void renderFluid(GeoSink sink, int light, int overlay, FluidStack stack) {
        if (stack.isEmpty()) return;

        sink.draw(RenderUtils.getFluidRenderType(), (pose, cons) -> {
            CCRenderState ccrs = CCRenderState.instance();
            ccrs.reset();
            ccrs.brightness = light;
            ccrs.overlay = overlay;
            RenderUtils.renderFluidCuboid(ccrs, new Matrix4(pose.pose()), RenderUtils.getFluidRenderType(), type -> cons, stack, new Cuboid6(0.22, 0.12, 0.22, 0.78, 0.121 + 0.63, 0.78), stack.getAmount() / (16D * FluidUtils.B), 0.75);
            ccrs.reset();
        });
    }

    public static class State extends BlockEntityRenderState {

        public int rotation;
        public float valveRot;
        public Frequency freq = new Frequency();
        public int pearlOffset;
        public FluidStack fluid = FluidStack.EMPTY;
    }
}
