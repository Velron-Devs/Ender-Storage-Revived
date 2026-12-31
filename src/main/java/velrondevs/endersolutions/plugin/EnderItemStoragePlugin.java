package velrondevs.endersolutions.plugin;

import velrondevs.endersolutions.api.EnderStoragePlugin;
import velrondevs.endersolutions.api.Frequency;
import velrondevs.endersolutions.api.StorageType;
import velrondevs.endersolutions.manager.EnderStorageManager;
import velrondevs.endersolutions.network.EnderStorageSPH;
import velrondevs.endersolutions.storage.EnderItemStorage;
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
