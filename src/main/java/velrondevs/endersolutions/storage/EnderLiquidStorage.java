package velrondevs.endersolutions.storage;

import velrondevs.endersolutions.api.AbstractEnderStorage;
import velrondevs.endersolutions.api.Frequency;
import velrondevs.endersolutions.api.StorageType;
import velrondevs.endersolutions.manager.EnderStorageManager;
import net.neoforged.neoforge.fluids.FluidType;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;

public class EnderLiquidStorage extends AbstractEnderStorage {

    public static final StorageType<EnderLiquidStorage> TYPE = new StorageType<>("liquid");

    public static final int CAPACITY = 16 * FluidType.BUCKET_VOLUME;

    private class Tank extends FluidStacksResourceHandler {

        public Tank(int capacity) {
            super(1, capacity);
        }

        public FluidStack getFluid() {
            return stacks.get(0);
        }

        public void setFluidSilently(FluidStack stack) {
            stacks.set(0, stack);
        }

        @Override
        protected void onContentsChanged(int index, FluidStack previousContents) {
            setDirty();
        }
    }

    private final Tank tank;

    public EnderLiquidStorage(EnderStorageManager manager, Frequency freq) {
        super(manager, freq);
        tank = new Tank(CAPACITY);
    }

    @Override
    public void clearStorage() {
        tank.setFluidSilently(FluidStack.EMPTY);
        setDirty();
    }

    @Override
    public void loadFromTag(CompoundTag tag, HolderLookup.Provider registries) {
        FluidStack stack = tag.getCompound("tank")
                .flatMap(tankTag -> tankTag.getCompound("Fluid"))
                .flatMap(fluidTag -> FluidStack.CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE), fluidTag).result())
                .orElse(FluidStack.EMPTY);
        tank.setFluidSilently(stack);
    }

    @Override
    public String type() {
        return "liquid";
    }

    @Override
    public CompoundTag saveToTag(HolderLookup.Provider registries) {
        CompoundTag tankTag = new CompoundTag();
        FluidStack fluid = tank.getFluid();
        if (!fluid.isEmpty()) {
            tankTag.put("Fluid", FluidStack.CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), fluid).getOrThrow());
        }

        CompoundTag compound = new CompoundTag();
        compound.put("tank", tankTag);
        return compound;
    }

    public ResourceHandler<FluidResource> getHandler() {
        return tank;
    }

    public FluidStack getFluid() {
        return tank.getFluid().copy();
    }

    public int getFluidAmount() {
        return tank.getFluid().getAmount();
    }

    public int getCapacity() {
        return CAPACITY;
    }
}
