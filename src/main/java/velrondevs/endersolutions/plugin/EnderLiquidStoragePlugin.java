package velrondevs.endersolutions.plugin;

import velrondevs.endersolutions.api.EnderStoragePlugin;
import velrondevs.endersolutions.api.Frequency;
import velrondevs.endersolutions.api.StorageType;
import velrondevs.endersolutions.manager.EnderStorageManager;
import velrondevs.endersolutions.storage.EnderLiquidStorage;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

public class EnderLiquidStoragePlugin implements EnderStoragePlugin<EnderLiquidStorage> {

    @Override
    public EnderLiquidStorage createEnderStorage(EnderStorageManager manager, Frequency freq) {
        return new EnderLiquidStorage(manager, freq);
    }

    @Override
    public StorageType<EnderLiquidStorage> identifier() {
        return EnderLiquidStorage.TYPE;
    }

    @Override
    public void sendClientInfo(ServerPlayer player, List<EnderLiquidStorage> list) {
    }
}
