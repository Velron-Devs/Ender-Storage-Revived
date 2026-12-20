package velrondevs.enderstorage.init;

import velrondevs.enderstorage.client.Shaders;
import velrondevs.enderstorage.client.gui.GuiEnderItemStorage;
import velrondevs.enderstorage.client.render.entity.TankLayerRenderer;
import velrondevs.enderstorage.client.render.tile.RenderTileEnderChest;
import velrondevs.enderstorage.client.render.tile.RenderTileEnderTank;
import velrondevs.enderstorage.config.EnderStorageConfig;
import velrondevs.enderstorage.item.client.PouchProperties;
import net.covers1624.quack.util.CrashLock;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.world.entity.player.PlayerModelType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

import static velrondevs.enderstorage.init.EnderStorageModContent.*;

/**
 * Created by covers1624 on 6/4/22.
 */
public class ClientInit {

    private static final CrashLock LOCK = new CrashLock("Already Initialized.");

    public static void init(IEventBus modBus) {
        LOCK.lock();

        modBus.addListener(ClientInit::onRegisterRenderers);
        modBus.addListener(ClientInit::onAddRenderLayers);
        modBus.addListener(ClientInit::onRegisterMenuScreens);
        PouchProperties.init(modBus);
        Shaders.init(modBus);
    }

    private static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ENDER_CHEST_TILE.get(), RenderTileEnderChest::new);
        event.registerBlockEntityRenderer(ENDER_TANK_TILE.get(), RenderTileEnderTank::new);
    }

    private static void onAddRenderLayers(EntityRenderersEvent.AddLayers event) {
        if (!EnderStorageConfig.disableCreatorVisuals) {
            for (PlayerModelType skin : event.getSkins()) {
                AvatarRenderer<AbstractClientPlayer> skinRenderer = event.getPlayerRenderer(skin);
                if (skinRenderer != null) {
                    skinRenderer.addLayer(new TankLayerRenderer(skinRenderer));
                }
            }
        }
    }

    private static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
        event.register(ENDER_ITEM_STORAGE.get(), GuiEnderItemStorage::new);
    }
}
