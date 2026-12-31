package velrondevs.endersolutions.network;

import velrondevs.endersolutions.api.Frequency;
import velrondevs.endersolutions.lib.packet.ICustomPacketHandler.IServerPacketHandler;
import velrondevs.endersolutions.lib.packet.PacketCustom;
import net.minecraft.network.protocol.game.ServerGamePacketListener;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.Nullable;

import static velrondevs.endersolutions.network.EnderStorageNetwork.S_VISIBILITY;

public class EnderStorageSPH implements IServerPacketHandler {

    @Override
    public void handlePacket(PacketCustom packet, ServerPlayer sender) {
        switch (packet.getType()) {
            case S_VISIBILITY:
                TankSynchroniser.handleVisiblityPacket(sender, packet);
                break;
        }
    }

    public static void sendOpenUpdateTo(@Nullable ServerPlayer player, Frequency freq, boolean open) {
        PacketCustom packet = new PacketCustom(EnderStorageNetwork.NET_CHANNEL, EnderStorageNetwork.C_SET_CLIENT_OPEN, ServerLifecycleHooks.getCurrentServer().registryAccess());
        freq.writeToPacket(packet);
        packet.writeBoolean(open);
        packet.sendToPlayer(player);
    }
}
