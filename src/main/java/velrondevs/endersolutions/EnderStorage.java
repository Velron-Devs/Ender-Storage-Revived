package velrondevs.endersolutions;

import velrondevs.endersolutions.config.EnderStorageConfig;
import velrondevs.endersolutions.init.ClientInit;
import velrondevs.endersolutions.init.DataGenerators;
import velrondevs.endersolutions.init.EnderStorageModContent;
import velrondevs.endersolutions.manager.EnderStorageManager;
import velrondevs.endersolutions.network.EnderStorageNetwork;
import velrondevs.endersolutions.network.TankSynchroniser;
import velrondevs.endersolutions.plugin.EnderItemStoragePlugin;
import velrondevs.endersolutions.plugin.EnderLiquidStoragePlugin;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.Nullable;

import static velrondevs.endersolutions.EnderStorage.MOD_ID;
import static java.util.Objects.requireNonNull;

@Mod (MOD_ID)
public class EnderStorage {

    public static final String MOD_ID = "endersolutions";

    private static @Nullable ModContainer container;

    public EnderStorage(ModContainer container, IEventBus modBus) {
        EnderStorage.container = container;
        EnderStorageConfig.load(container, modBus);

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

}
