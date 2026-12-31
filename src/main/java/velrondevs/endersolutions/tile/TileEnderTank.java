package velrondevs.endersolutions.tile;

import velrondevs.endersolutions.init.EnderStorageModContent;
import velrondevs.endersolutions.manager.EnderStorageManager;
import velrondevs.endersolutions.network.EnderStorageNetwork;
import velrondevs.endersolutions.network.TankSynchroniser;
import velrondevs.endersolutions.storage.EnderLiquidStorage;
import velrondevs.endersolutions.lib.capability.CapabilityCache;
import velrondevs.endersolutions.lib.data.MCDataInput;
import velrondevs.endersolutions.lib.data.MCDataOutput;
import velrondevs.endersolutions.lib.fluid.FluidUtils;
import velrondevs.endersolutions.lib.math.MathHelper;
import velrondevs.endersolutions.lib.packet.PacketCustom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidUtil;
import org.jetbrains.annotations.Nullable;

public class TileEnderTank extends TileFrequencyOwner {

    public int rotation;
    public final EnderTankState liquid_state = new EnderTankState();
    public final PressureState pressure_state = new PressureState();
    private final CapabilityCache capCache = new CapabilityCache();

    private @Nullable ResourceHandler<FluidResource> fluidHandler;

    private boolean described;

    public TileEnderTank(BlockPos pos, BlockState state) {
        super(EnderStorageModContent.ENDER_TANK_TILE.get(), pos, state);
    }

    @Override
    public void tick() {
        super.tick();
        assert level != null;
        pressure_state.update(level.isClientSide());
        if (!level.isClientSide() && pressure_state.a_pressure) {
            ejectLiquid();
        }

        liquid_state.update(level.isClientSide());
    }

    @Override
    public void setLevel(Level p_155231_) {
        super.setLevel(p_155231_);
        if (p_155231_ instanceof ServerLevel serverLevel) {
            capCache.setLevelPos(serverLevel, getBlockPos());
        }
    }

    private void ejectLiquid() {
        ResourceHandler<FluidResource> source = getStorage().getHandler();
        for (Direction side : Direction.values()) {
            ResourceHandler<FluidResource> dest = capCache.getCapability(Capabilities.Fluid.BLOCK, side);
            if (dest != null) {
                ResourceHandlerUtil.move(source, dest, resource -> true, 100, null);
            }
        }
    }

    @Override
    public void onFrequencySet() {
        if (level == null) {
            return;
        }
        if (!level.isClientSide()) {
            liquid_state.setFrequency(frequency);
        }
        invalidateCapabilities();
        fluidHandler = null;
    }

    @Override
    public EnderLiquidStorage getStorage() {
        assert level != null;
        return EnderStorageManager.instance(level.isClientSide()).getStorage(frequency, EnderLiquidStorage.TYPE);
    }

    @Override
    public void onPlaced(@Nullable LivingEntity entity) {
        assert level != null;
        rotation = entity != null ? (int) Math.floor(entity.getYRot() * 4 / 360 + 2.5D) & 3 : 0;
        pressure_state.b_rotate = pressure_state.a_rotate = pressure_state.approachRotate();
        if (!level.isClientSide()) {
            sendUpdatePacket();
        }
    }

    @Override
    public void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putByte("rot", (byte) rotation);
        output.putBoolean("ir", pressure_state.invert_redstone);
    }

    @Override
    public void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        liquid_state.setFrequency(frequency);
        rotation = input.getByteOr("rot", (byte) 0) & 3;
        pressure_state.invert_redstone = input.getBooleanOr("ir", false);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        FluidStack fluid = level != null && !level.isClientSide() ? getStorage().getFluid() : liquid_state.s_liquid;
        tag.store("liquid", FluidStack.OPTIONAL_CODEC, registries.createSerializationContext(NbtOps.INSTANCE), fluid);
        return tag;
    }

    @Override
    public void handleUpdateTag(ValueInput input) {
        super.handleUpdateTag(input);
        input.read("liquid", FluidStack.OPTIONAL_CODEC).ifPresent(fluid -> {
            liquid_state.s_liquid = fluid;
            liquid_state.c_liquid = fluid.copy();
        });
    }

    @Override
    public void writeToPacket(MCDataOutput packet) {
        super.writeToPacket(packet);
        packet.writeByte(rotation);
        packet.writeFluidStack(liquid_state.s_liquid);
        packet.writeBoolean(pressure_state.a_pressure);
    }

    @Override
    public void readFromPacket(MCDataInput packet) {
        super.readFromPacket(packet);
        liquid_state.setFrequency(frequency);
        rotation = packet.readUByte() & 3;
        liquid_state.s_liquid = packet.readFluidStack();
        pressure_state.a_pressure = packet.readBoolean();
        if (!described) {
            liquid_state.c_liquid = liquid_state.s_liquid;
            pressure_state.b_rotate = pressure_state.a_rotate = pressure_state.approachRotate();
        }
        described = true;
    }

    @Override
    public boolean activate(Player player, int subHit, InteractionHand hand) {
        if (subHit == 4) {
            pressure_state.invert();
            return true;
        }
        return FluidUtil.interactWithFluidHandler(player, hand, getBlockPos(), getStorage().getHandler(), null);
    }

    @Override
    public int getLightValue() {
        if (liquid_state.s_liquid.getAmount() > 0) {
            return FluidUtils.getLuminosity(liquid_state.c_liquid, liquid_state.s_liquid.getAmount() / 16D);
        }

        return 0;
    }

    @Override
    public boolean redstoneInteraction() {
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
        EnderLiquidStorage storage = getStorage();
        int amount = storage.getFluidAmount();
        return amount * 14 / storage.getCapacity() + (amount > 0 ? 1 : 0);
    }

    public ResourceHandler<FluidResource> getFluidHandler() {
        if (fluidHandler == null) {
            fluidHandler = getStorage().getHandler();
        }
        return fluidHandler;
    }
    public class EnderTankState extends TankSynchroniser.TankState {

        @Override
        public void sendSyncPacket() {
            PacketCustom packet = new PacketCustom(EnderStorageNetwork.NET_CHANNEL, EnderStorageNetwork.C_LIQUID_SYNC, level.registryAccess());
            packet.writePos(getBlockPos());
            packet.writeFluidStack(s_liquid);
            packet.sendToChunk(TileEnderTank.this);
        }

        @Override
        public void onLiquidChanged() {
            assert level != null;
            level.getChunkSource().getLightEngine().checkBlock(worldPosition);
        }
    }

    public class PressureState {

        public boolean invert_redstone;
        public boolean a_pressure;
        public boolean b_pressure;

        public double a_rotate;
        public double b_rotate;

        public void update(boolean client) {
            assert level != null;
            if (client) {
                b_rotate = a_rotate;
                a_rotate = MathHelper.approachExp(a_rotate, approachRotate(), 0.5, 20);
            } else {
                b_pressure = a_pressure;
                a_pressure = level.hasNeighborSignal(getBlockPos()) != invert_redstone;
                if (a_pressure != b_pressure) {
                    sendSyncPacket();
                }
            }
        }

        public double approachRotate() {
            return a_pressure ? -90 : 90;
        }

        private void sendSyncPacket() {
            PacketCustom packet = new PacketCustom(EnderStorageNetwork.NET_CHANNEL, EnderStorageNetwork.C_PRESSURE_SYNC, level.registryAccess());
            packet.writePos(getBlockPos());
            packet.writeBoolean(a_pressure);
            packet.sendToChunk(TileEnderTank.this);
        }

        public void invert() {
            assert level != null;
            invert_redstone = !invert_redstone;
            level.getChunk(worldPosition).markUnsaved();
        }
    }
}
