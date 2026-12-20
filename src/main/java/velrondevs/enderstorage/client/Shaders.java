package velrondevs.enderstorage.client;

import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.covers1624.quack.util.CrashLock;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.blockentity.AbstractEndPortalRenderer;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

import static velrondevs.enderstorage.EnderStorage.MOD_ID;

/**
 * Created by covers1624 on 6/4/22.
 */
public class Shaders {

    private static final CrashLock LOCK = new CrashLock("Already Initialized");

    public static final RenderPipeline STARFIELD_PIPELINE = RenderPipeline.builder(RenderPipelines.MATRICES_PROJECTION_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath(MOD_ID, "pipeline/starfield"))
            .withVertexShader(Identifier.fromNamespaceAndPath(MOD_ID, "core/starfield"))
            .withFragmentShader(Identifier.fromNamespaceAndPath(MOD_ID, "core/starfield"))
            .withSampler("Sampler0")
            .withVertexFormat(DefaultVertexFormat.POSITION_TEX, VertexFormat.Mode.QUADS)
            .withDepthStencilState(DepthStencilState.DEFAULT)
            .build();

    public static final RenderType STARFIELD_TYPE = RenderType.create(
            "enderstorage_starfield",
            RenderSetup.builder(STARFIELD_PIPELINE)
                    .withTexture("Sampler0", AbstractEndPortalRenderer.END_PORTAL_LOCATION)
                    .createRenderSetup()
    );

    public static void init(IEventBus modBus) {
        LOCK.lock();
        modBus.addListener(Shaders::onRegisterPipelines);
    }

    private static void onRegisterPipelines(RegisterRenderPipelinesEvent event) {
        event.registerPipeline(STARFIELD_PIPELINE);
    }
}
