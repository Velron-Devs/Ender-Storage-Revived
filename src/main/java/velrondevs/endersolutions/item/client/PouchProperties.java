package velrondevs.endersolutions.item.client;

import velrondevs.endersolutions.api.Frequency;
import velrondevs.endersolutions.manager.EnderStorageManager;
import velrondevs.endersolutions.storage.EnderItemStorage;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.resources.Identifier;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterConditionalItemModelPropertyEvent;
import net.neoforged.neoforge.client.event.RegisterRangeSelectItemModelPropertyEvent;
import org.jetbrains.annotations.Nullable;

import static velrondevs.endersolutions.EnderStorage.MOD_ID;

public class PouchProperties {

    public static final Identifier OWNED_ID = Identifier.fromNamespaceAndPath(MOD_ID, "owned");
    public static final Identifier OPEN_ID = Identifier.fromNamespaceAndPath(MOD_ID, "open");
    public static final Identifier COLOUR_ID = Identifier.fromNamespaceAndPath(MOD_ID, "colour");

    public static void init(IEventBus modBus) {
        modBus.addListener(PouchProperties::onRegisterConditional);
        modBus.addListener(PouchProperties::onRegisterRange);
    }

    private static void onRegisterConditional(RegisterConditionalItemModelPropertyEvent event) {
        event.register(OWNED_ID, Owned.MAP_CODEC);
        event.register(OPEN_ID, Open.MAP_CODEC);
    }

    private static void onRegisterRange(RegisterRangeSelectItemModelPropertyEvent event) {
        event.register(COLOUR_ID, Colour.MAP_CODEC);
    }

    public record Owned() implements ConditionalItemModelProperty {

        public static final Owned INSTANCE = new Owned();
        public static final MapCodec<Owned> MAP_CODEC = MapCodec.unit(INSTANCE);

        @Override
        public boolean get(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner, int seed, ItemDisplayContext displayContext) {
            return Frequency.readFromStack(stack).hasOwner();
        }

        @Override
        public MapCodec<Owned> type() {
            return MAP_CODEC;
        }
    }

    public record Open() implements ConditionalItemModelProperty {

        public static final Open INSTANCE = new Open();
        public static final MapCodec<Open> MAP_CODEC = MapCodec.unit(INSTANCE);

        @Override
        public boolean get(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner, int seed, ItemDisplayContext displayContext) {
            return EnderStorageManager.instance(true).getStorage(Frequency.readFromStack(stack), EnderItemStorage.TYPE).openCount() > 0;
        }

        @Override
        public MapCodec<Open> type() {
            return MAP_CODEC;
        }
    }

    public enum Side implements StringRepresentable {
        LEFT("left"),
        MIDDLE("middle"),
        RIGHT("right");

        public static final StringRepresentable.EnumCodec<Side> CODEC = StringRepresentable.fromEnum(Side::values);

        private final String name;

        Side(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    public record Colour(Side side) implements RangeSelectItemModelProperty {

        public static final MapCodec<Colour> MAP_CODEC = Side.CODEC.fieldOf("side").xmap(Colour::new, Colour::side);

        @Override
        public float get(ItemStack stack, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
            Frequency freq = Frequency.readFromStack(stack);
            return switch (side) {
                case LEFT -> freq.left().ordinal();
                case MIDDLE -> freq.middle().ordinal();
                case RIGHT -> freq.right().ordinal();
            };
        }

        @Override
        public MapCodec<Colour> type() {
            return MAP_CODEC;
        }
    }
}
