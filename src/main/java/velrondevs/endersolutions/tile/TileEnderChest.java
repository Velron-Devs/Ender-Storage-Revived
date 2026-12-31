package velrondevs.endersolutions.tile;

import velrondevs.endersolutions.config.EnderStorageConfig;
import velrondevs.endersolutions.init.EnderStorageModContent;
import velrondevs.endersolutions.manager.EnderStorageManager;
import velrondevs.endersolutions.storage.EnderItemStorage;
import velrondevs.endersolutions.lib.data.MCDataInput;
import velrondevs.endersolutions.lib.data.MCDataOutput;
import velrondevs.endersolutions.lib.math.MathHelper;
import velrondevs.endersolutions.lib.packet.PacketCustom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import org.jetbrains.annotations.Nullable;

import static net.minecraft.sounds.SoundEvents.*;

public class TileEnderChest extends TileFrequencyOwner {

    public double a_lidAngle;
    public double b_lidAngle;
    public int c_numOpen;
    public int rotation;

    private @Nullable ResourceHandler<ItemResource> itemHandler;

    public TileEnderChest(BlockPos pos, BlockState state) {
        super(EnderStorageModContent.ENDER_CHEST_TILE.get(), pos, state);
    }

    @Override
    public void tick() {
        super.tick();

        assert level != null;
        if (!level.isClientSide() && (level.getGameTime() % 20 == 0 || c_numOpen != getStorage().getNumOpen())) {
            c_numOpen = getStorage().getNumOpen();
            level.blockEvent(getBlockPos(), getBlockState().getBlock(), 1, c_numOpen);
            level.updateNeighborsAt(worldPosition, getBlockState().getBlock());
        }

        b_lidAngle = a_lidAngle;
        a_lidAngle = MathHelper.approachLinear(a_lidAngle, c_numOpen > 0 ? 1 : 0, 0.1);

        if (b_lidAngle >= 0.5 && a_lidAngle < 0.5) {
            level.playSound(null, getBlockPos(), EnderStorageConfig.useVanillaEnderChestSounds ? ENDER_CHEST_CLOSE : CHEST_CLOSE, SoundSource.BLOCKS, 0.5F, level.getRandom().nextFloat() * 0.1F + 0.9F);
        } else if (b_lidAngle == 0 && a_lidAngle > 0) {
            level.playSound(null, getBlockPos(), EnderStorageConfig.useVanillaEnderChestSounds ? ENDER_CHEST_OPEN : CHEST_OPEN, SoundSource.BLOCKS, 0.5F, level.getRandom().nextFloat() * 0.1F + 0.9F);
        }
    }

    @Override
    public boolean triggerEvent(int id, int type) {
        if (id == 1) {
            c_numOpen = type;
            return true;
        }
        return false;
    }

    public double getRadianLidAngle(float frame) {
        double a = MathHelper.interpolate(b_lidAngle, a_lidAngle, frame);
        a = 1.0F - a;
        a = 1.0F - a * a * a;
        return a * 3.141593 * -0.5;
    }

    @Override
    public EnderItemStorage getStorage() {
        assert level != null;
        return EnderStorageManager.instance(level.isClientSide()).getStorage(frequency, EnderItemStorage.TYPE);
    }

    @Override
    public void onFrequencySet() {
        invalidateCapabilities();
        itemHandler = null;
    }

    @Override
    public void writeToPacket(MCDataOutput packet) {
        super.writeToPacket(packet);
        packet.writeByte(rotation);
    }

    @Override
    public void readFromPacket(MCDataInput packet) {
        super.readFromPacket(packet);
        rotation = packet.readUByte() & 3;
    }

    @Override
    public void onPlaced(@Nullable LivingEntity entity) {
        assert level != null;
        rotation = entity != null ? (int) Math.floor(entity.getYRot() * 4 / 360 + 2.5D) & 3 : 0;
        onFrequencySet();
        if (!level.isClientSide()) {
            sendUpdatePacket();
        }
    }

    @Override
    public void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putByte("rot", (byte) rotation);
    }

    @Override
    public void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        rotation = input.getByteOr("rot", (byte) 0) & 3;
    }
    @Override
    public boolean activate(Player player, int subHit, InteractionHand hand) {
        getStorage().openContainer((ServerPlayer) player, Component.translatable(getBlockState().getBlock().getDescriptionId()));
        return true;
    }

    @Override
    public boolean rotate() {
        assert level != null;
        if (!level.isClientSide()) {
            rotation = (rotation + 1) % 4;
            sendUpdatePacket();
        }
        return true;
    }

    @Override
    public int comparatorOutput() {
        return ResourceHandlerUtil.getRedstoneSignalFromResourceHandler(getItemHandler());
    }

    public ResourceHandler<ItemResource> getItemHandler() {
        if (itemHandler == null) {
            itemHandler = VanillaContainerWrapper.of(getStorage());
        }
        return itemHandler;
    }
}
