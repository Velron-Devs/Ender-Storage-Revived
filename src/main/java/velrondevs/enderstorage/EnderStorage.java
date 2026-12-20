package velrondevs.enderstorage;

import velrondevs.enderstorage.config.EnderStorageConfig;
import velrondevs.enderstorage.init.ClientInit;
import velrondevs.enderstorage.init.DataGenerators;
import velrondevs.enderstorage.init.EnderStorageModContent;
import velrondevs.enderstorage.manager.EnderStorageManager;
import velrondevs.enderstorage.network.EnderStorageNetwork;
import velrondevs.enderstorage.network.TankSynchroniser;
import velrondevs.enderstorage.plugin.EnderItemStoragePlugin;
import velrondevs.enderstorage.plugin.EnderLiquidStoragePlugin;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.Nullable;

import static velrondevs.enderstorage.EnderStorage.MOD_ID;
import static java.util.Objects.requireNonNull;

@Mod (MOD_ID)
public class EnderStorage {

    public static final String MOD_ID = "enderstorage";

    private static @Nullable ModContainer container;

    public EnderStorage(ModContainer container, IEventBus modBus) {
        EnderStorage.container = container;
        EnderStorageConfig.load();

        EnderStorageModContent.init(modBus);
        if (FMLEnvironment.getDist().isClient()) {
            ClientInit.init(modBus);
        }

        EnderStorageNetwork.init(modBus);

        EnderStorageManager.init();
        EnderStorageManager.registerPlugin(new EnderItemStoragePlugin());
        EnderStorageManager.registerPlugin(new EnderLiquidStoragePlugin());

        NeoForge.EVENT_BUS.register(new EnderStorageManager.EnderStorageSaveHandler());
        NeoForge.EVENT_BUS.register(new TankSynchroniser());

        DataGenerators.init(modBus);
    }

    public static ModContainer container() {
        return requireNonNull(container);
    }

    //    @Mod.EventHandler
    //    public void serverStarting(FMLServerStartingEvent event) {
    //        event.registerServerCommand(new EnderStorageCommand());
    //    }

}
