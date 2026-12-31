package velrondevs.endersolutions.init;

import velrondevs.endersolutions.client.Shaders;
import velrondevs.endersolutions.client.gui.GuiEnderItemStorage;
import velrondevs.endersolutions.client.render.entity.TankLayerRenderer;
import velrondevs.endersolutions.client.render.tile.RenderTileEnderChest;
import velrondevs.endersolutions.client.render.tile.RenderTileEnderTank;
import velrondevs.endersolutions.config.EnderStorageConfig;
import velrondevs.endersolutions.item.client.PouchProperties;
import velrondevs.endersolutions.lib.model.ClassModelLoader;
import velrondevs.endersolutions.lib.render.CCRenderEventHandler;
import velrondevs.endersolutions.lib.quack.util.CrashLock;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerModelType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterItemModelsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

import static velrondevs.endersolutions.EnderStorage.MOD_ID;
import static velrondevs.endersolutions.init.EnderStorageModContent.*;


public class ClientInit {

    private static final CrashLock LOCK = new CrashLock("Already Initialized.");

    public static void init(IEventBus modBus) {
        LOCK.lock();

        modBus.addListener(ClientInit::onRegisterRenderers);
        modBus.addListener(ClientInit::onAddRenderLayers);
        modBus.addListener(ClientInit::onRegisterMenuScreens);
        modBus.addListener(ClientInit::onRegisterItemModels);
        CCRenderEventHandler.init();
        PouchProperties.init(modBus);
        Shaders.init(modBus);
    }

    private static void onRegisterItemModels(RegisterItemModelsEvent event) {
        event.register(Identifier.fromNamespaceAndPath(MOD_ID, "class"), ClassModelLoader.Item.MAP_CODEC);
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
