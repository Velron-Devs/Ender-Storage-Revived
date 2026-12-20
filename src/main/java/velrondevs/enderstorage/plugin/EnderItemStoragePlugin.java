package velrondevs.enderstorage.plugin;

import velrondevs.enderstorage.api.EnderStoragePlugin;
import velrondevs.enderstorage.api.Frequency;
import velrondevs.enderstorage.api.StorageType;
import velrondevs.enderstorage.manager.EnderStorageManager;
import velrondevs.enderstorage.network.EnderStorageSPH;
import velrondevs.enderstorage.storage.EnderItemStorage;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

public class EnderItemStoragePlugin implements EnderStoragePlugin<EnderItemStorage> {

    @Override
    public EnderItemStorage createEnderStorage(EnderStorageManager manager, Frequency freq) {
        return new EnderItemStorage(manager, freq);
    }

    @Override
    public StorageType<EnderItemStorage> identifier() {
        return EnderItemStorage.TYPE;
    }

    @Override
    public void sendClientInfo(ServerPlayer player, List<EnderItemStorage> list) {
        for (EnderItemStorage inv : list) {
            if (inv.openCount() > 0) {
                EnderStorageSPH.sendOpenUpdateTo(player, inv.freq, true);
            }
        }
    }
}
