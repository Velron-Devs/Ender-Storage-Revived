package velrondevs.endersolutions.config;

import com.mojang.logging.LogUtils;
import velrondevs.endersolutions.lib.quack.util.CrashLock;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

public class EnderStorageConfig {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final CrashLock LOCK = new CrashLock("Already initialized.");

    private static final ModConfigSpec SPEC;
    private static final ModConfigSpec.ConfigValue<String> PERSONAL_ITEM;
    private static final ModConfigSpec.BooleanValue ANARCHY_MODE;
    private static final ModConfigSpec.IntValue STORAGE_SIZE;
    private static final ModConfigSpec.BooleanValue DISABLE_CREATOR_VISUALS;
    private static final ModConfigSpec.BooleanValue USE_VANILLA_ENDER_CHEST_SOUNDS;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        PERSONAL_ITEM = builder
                .comment("The RegistryName for the Item to lock EnderChests and Tanks.")
                .define("personalItem", "minecraft:diamond");
        ANARCHY_MODE = builder
                .comment("Causes chests to lose personal settings and drop the diamond on break.")
                .define("anarchyMode", false);
        STORAGE_SIZE = builder
                .comment("The size of each inventory of EnderStorage, 0 = 3x3, 1 = 3x9, 2 = 6x9, default = 2")
                .defineInRange("item_storage_size", 2, 0, 2);
        DISABLE_CREATOR_VISUALS = builder
                .comment("Disables the tank on top of creators heads.")
                .define("disableCreatorVisuals", false);
        USE_VANILLA_ENDER_CHEST_SOUNDS = builder
                .comment("Enable this to make EnderStorage use vanilla's EnderChest sounds instead of the standard chest.")
                .define("useVanillaEnderChestsSounds", false);
        SPEC = builder.build();
    }

    @Nullable
    private static ItemStack personalItem;
    public static boolean anarchyMode;
    public static int storageSize = 2;

    public static boolean disableCreatorVisuals;
    public static boolean useVanillaEnderChestSounds;

    public static void load(ModContainer container, IEventBus modBus) {
        LOCK.lock();

        container.registerConfig(ModConfig.Type.COMMON, SPEC);
        modBus.addListener((ModConfigEvent.Loading event) -> onConfigEvent(event.getConfig()));
        modBus.addListener((ModConfigEvent.Reloading event) -> onConfigEvent(event.getConfig()));
    }

    private static void onConfigEvent(ModConfig config) {
        if (config.getSpec() != SPEC) return;

        personalItem = null;
        anarchyMode = ANARCHY_MODE.get();
        storageSize = STORAGE_SIZE.get();
        disableCreatorVisuals = DISABLE_CREATOR_VISUALS.get();
        useVanillaEnderChestSounds = USE_VANILLA_ENDER_CHEST_SOUNDS.get();
    }

    public static ItemStack getPersonalItem() {
        if (personalItem == null) {
            String name = PERSONAL_ITEM.get();
            Identifier id = Identifier.tryParse(name);
            Item item = id != null ? BuiltInRegistries.ITEM.getOptional(id).orElse(Items.AIR) : Items.AIR;
            if (item == Items.AIR) {
                LOGGER.error("Invalid personal item in config. Got: '{}. Resetting to default.", name);
                item = Items.DIAMOND;
                PERSONAL_ITEM.set(PERSONAL_ITEM.getDefault());
                PERSONAL_ITEM.save();
            }
            personalItem = new ItemStack(item);
        }
        return personalItem;
    }
}
