package velrondevs.enderstorage.plugin;

import velrondevs.enderstorage.api.EnderStoragePlugin;
import velrondevs.enderstorage.api.Frequency;
import velrondevs.enderstorage.api.StorageType;
import velrondevs.enderstorage.manager.EnderStorageManager;
import velrondevs.enderstorage.storage.EnderLiquidStorage;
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
