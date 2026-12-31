package velrondevs.endersolutions.init;

import velrondevs.endersolutions.client.render.item.EnderChestItemRender;
import velrondevs.endersolutions.client.render.item.EnderTankItemRender;
import velrondevs.endersolutions.item.client.PouchProperties;
import velrondevs.endersolutions.recipe.CreateRecipe;
import velrondevs.endersolutions.recipe.ReColourRecipe;
import velrondevs.endersolutions.lib.colour.EnumColour;
import velrondevs.endersolutions.lib.datagen.ItemModelProvider;
import velrondevs.endersolutions.lib.util.CCLTags;
import com.google.gson.JsonObject;
import velrondevs.endersolutions.lib.quack.util.CrashLock;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.RangeSelectItemModel;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.conditions.WithConditions;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ItemTagsProvider;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

import static velrondevs.endersolutions.EnderStorage.MOD_ID;
import static velrondevs.endersolutions.init.EnderStorageModContent.*;

public class DataGenerators {

    private static final CrashLock LOCK = new CrashLock("Already Initialized.");

    public static void init(IEventBus modBus) {
        LOCK.lock();

        modBus.addListener(DataGenerators::gatherClientData);
    }

    private static void gatherClientData(GatherDataEvent.Client event) {
        event.createProvider(BlockStates::new);
        event.createProvider(ItemModels::new);
        event.createProvider(BlockTagGen::new);
        event.createProvider(ItemTagGen::new);
        event.createProvider((output, lookupProvider) -> new Recipes(lookupProvider, output));
    }

    private static class ItemModels extends ItemModelProvider {

        public ItemModels(PackOutput output) {
            super(output, MOD_ID);
        }

        @Override
        protected void registerModels() {
            clazz(ENDER_CHEST_ITEM.get(), EnderChestItemRender.class);
            clazz(ENDER_TANK_ITEM.get(), EnderTankItemRender.class);

            SimpleItemModelBuilder pouch = generated(ENDER_POUCH.get())
                    .noTexture();

            ItemModel.Unbaked closed = pouch.model("closed", m -> m.parent(GENERATED).texture("layer0", modLoc("item/pouch/closed")));
            ItemModel.Unbaked open = pouch.model("open", m -> m.parent(GENERATED).texture("layer0", modLoc("item/pouch/open")));
            ItemModel.Unbaked ownedClosed = pouch.model("owned_closed", m -> m.parent(GENERATED).texture("layer0", modLoc("item/pouch/owned_closed")));
            ItemModel.Unbaked ownedOpen = pouch.model("owned_open", m -> m.parent(GENERATED).texture("layer0", modLoc("item/pouch/owned_open")));
            ItemModel.Unbaked bag = ItemModelUtils.conditional(
                    PouchProperties.Owned.INSTANCE,
                    ItemModelUtils.conditional(PouchProperties.Open.INSTANCE, ownedOpen, ownedClosed),
                    ItemModelUtils.conditional(PouchProperties.Open.INSTANCE, open, closed)
            );

            List<ItemModel.Unbaked> layers = new ArrayList<>();
            layers.add(bag);

            for (PouchProperties.Side side : PouchProperties.Side.values()) {
                String sideName = side.getSerializedName();
                List<RangeSelectItemModel.Entry> entries = new ArrayList<>();
                ItemModel.Unbaked fallback = null;
                for (EnumColour colour : EnumColour.values()) {
                    String col = colour.getSerializedName();
                    ItemModel.Unbaked model = pouch.model("button_" + sideName + "_" + col, m -> m
                            .parent(GENERATED)
                            .texture("layer0", modLoc("item/pouch/buttons/" + sideName + "/" + col))
                    );
                    if (fallback == null) {
                        fallback = model;
                    }
                    entries.add(ItemModelUtils.override(model, colour.ordinal()));
                }
                layers.add(ItemModelUtils.rangeSelect(new PouchProperties.Colour(side), fallback, entries));
            }

            pouch.itemModel(ItemModelUtils.composite(layers.toArray(new ItemModel.Unbaked[0])));
        }

        @Override
        public String getName() {
            return "EnderStorage Item models";
        }
    }

    private static class BlockStates extends ModelProvider {

        public BlockStates(PackOutput output) {
            super(output, MOD_ID);
        }

        @Override
        protected void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
            Identifier dummy = Identifier.fromNamespaceAndPath(MOD_ID, "block/dummy");
            blockModels.modelOutput.accept(dummy, () -> {
                JsonObject json = new JsonObject();
                json.addProperty("parent", "minecraft:block/block");
                JsonObject textures = new JsonObject();
                textures.addProperty("particle", "minecraft:block/obsidian");
                json.add("textures", textures);
                return json;
            });
            blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(ENDER_CHEST_BLOCK.get(), BlockModelGenerators.plainVariant(dummy)));
            blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(ENDER_TANK_BLOCK.get(), BlockModelGenerators.plainVariant(dummy)));
        }

        @Override
        protected Stream<? extends Holder<Block>> getKnownBlocks() {
            return Stream.<Holder<Block>>of(ENDER_CHEST_BLOCK, ENDER_TANK_BLOCK);
        }

        @Override
        protected Stream<? extends Holder<Item>> getKnownItems() {
            return Stream.empty();
        }

        @Override
        public String getName() {
            return "EnderStorage Block states";
        }
    }

    private static class BlockTagGen extends BlockTagsProvider {

        public BlockTagGen(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
            super(output, lookupProvider, MOD_ID);
        }

        @Override
        protected void addTags(HolderLookup.Provider pProvider) {
            tag(BlockTags.MINEABLE_WITH_PICKAXE)
                    .add(ENDER_CHEST_BLOCK.get())
                    .add(ENDER_TANK_BLOCK.get());
            tag(CCLTags.Blocks.WOOLS)
                    .addTag(CCLTags.Blocks.WOOLS_WHITE)
                    .addTag(CCLTags.Blocks.WOOLS_ORANGE)
                    .addTag(CCLTags.Blocks.WOOLS_MAGENTA)
                    .addTag(CCLTags.Blocks.WOOLS_LIGHT_BLUE)
                    .addTag(CCLTags.Blocks.WOOLS_YELLOW)
                    .addTag(CCLTags.Blocks.WOOLS_LIME)
                    .addTag(CCLTags.Blocks.WOOLS_PINK)
                    .addTag(CCLTags.Blocks.WOOLS_GRAY)
                    .addTag(CCLTags.Blocks.WOOLS_LIGHT_GRAY)
                    .addTag(CCLTags.Blocks.WOOLS_CYAN)
                    .addTag(CCLTags.Blocks.WOOLS_PURPLE)
                    .addTag(CCLTags.Blocks.WOOLS_BLUE)
                    .addTag(CCLTags.Blocks.WOOLS_BROWN)
                    .addTag(CCLTags.Blocks.WOOLS_GREEN)
                    .addTag(CCLTags.Blocks.WOOLS_RED)
                    .addTag(CCLTags.Blocks.WOOLS_BLACK);
            tag(CCLTags.Blocks.WOOLS_WHITE).add(Blocks.WHITE_WOOL);
            tag(CCLTags.Blocks.WOOLS_ORANGE).add(Blocks.ORANGE_WOOL);
            tag(CCLTags.Blocks.WOOLS_MAGENTA).add(Blocks.MAGENTA_WOOL);
            tag(CCLTags.Blocks.WOOLS_LIGHT_BLUE).add(Blocks.LIGHT_BLUE_WOOL);
            tag(CCLTags.Blocks.WOOLS_YELLOW).add(Blocks.YELLOW_WOOL);
            tag(CCLTags.Blocks.WOOLS_LIME).add(Blocks.LIME_WOOL);
            tag(CCLTags.Blocks.WOOLS_PINK).add(Blocks.PINK_WOOL);
            tag(CCLTags.Blocks.WOOLS_GRAY).add(Blocks.GRAY_WOOL);
            tag(CCLTags.Blocks.WOOLS_LIGHT_GRAY).add(Blocks.LIGHT_GRAY_WOOL);
            tag(CCLTags.Blocks.WOOLS_CYAN).add(Blocks.CYAN_WOOL);
            tag(CCLTags.Blocks.WOOLS_PURPLE).add(Blocks.PURPLE_WOOL);
            tag(CCLTags.Blocks.WOOLS_BLUE).add(Blocks.BLUE_WOOL);
            tag(CCLTags.Blocks.WOOLS_BROWN).add(Blocks.BROWN_WOOL);
            tag(CCLTags.Blocks.WOOLS_GREEN).add(Blocks.GREEN_WOOL);
            tag(CCLTags.Blocks.WOOLS_RED).add(Blocks.RED_WOOL);
            tag(CCLTags.Blocks.WOOLS_BLACK).add(Blocks.BLACK_WOOL);
        }
    }

    private static class ItemTagGen extends ItemTagsProvider {

        public ItemTagGen(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
            super(output, lookupProvider, MOD_ID);
        }

        @Override
        protected void addTags(HolderLookup.Provider pProvider) {
            tag(CCLTags.Items.WOOLS)
                    .addTag(CCLTags.Items.WOOLS_WHITE)
                    .addTag(CCLTags.Items.WOOLS_ORANGE)
                    .addTag(CCLTags.Items.WOOLS_MAGENTA)
                    .addTag(CCLTags.Items.WOOLS_LIGHT_BLUE)
                    .addTag(CCLTags.Items.WOOLS_YELLOW)
                    .addTag(CCLTags.Items.WOOLS_LIME)
                    .addTag(CCLTags.Items.WOOLS_PINK)
                    .addTag(CCLTags.Items.WOOLS_GRAY)
                    .addTag(CCLTags.Items.WOOLS_LIGHT_GRAY)
                    .addTag(CCLTags.Items.WOOLS_CYAN)
                    .addTag(CCLTags.Items.WOOLS_PURPLE)
                    .addTag(CCLTags.Items.WOOLS_BLUE)
                    .addTag(CCLTags.Items.WOOLS_BROWN)
                    .addTag(CCLTags.Items.WOOLS_GREEN)
                    .addTag(CCLTags.Items.WOOLS_RED)
                    .addTag(CCLTags.Items.WOOLS_BLACK);
            tag(CCLTags.Items.WOOLS_WHITE).add(Items.WHITE_WOOL);
            tag(CCLTags.Items.WOOLS_ORANGE).add(Items.ORANGE_WOOL);
            tag(CCLTags.Items.WOOLS_MAGENTA).add(Items.MAGENTA_WOOL);
            tag(CCLTags.Items.WOOLS_LIGHT_BLUE).add(Items.LIGHT_BLUE_WOOL);
            tag(CCLTags.Items.WOOLS_YELLOW).add(Items.YELLOW_WOOL);
            tag(CCLTags.Items.WOOLS_LIME).add(Items.LIME_WOOL);
            tag(CCLTags.Items.WOOLS_PINK).add(Items.PINK_WOOL);
            tag(CCLTags.Items.WOOLS_GRAY).add(Items.GRAY_WOOL);
            tag(CCLTags.Items.WOOLS_LIGHT_GRAY).add(Items.LIGHT_GRAY_WOOL);
            tag(CCLTags.Items.WOOLS_CYAN).add(Items.CYAN_WOOL);
            tag(CCLTags.Items.WOOLS_PURPLE).add(Items.PURPLE_WOOL);
            tag(CCLTags.Items.WOOLS_BLUE).add(Items.BLUE_WOOL);
            tag(CCLTags.Items.WOOLS_BROWN).add(Items.BROWN_WOOL);
            tag(CCLTags.Items.WOOLS_GREEN).add(Items.GREEN_WOOL);
            tag(CCLTags.Items.WOOLS_RED).add(Items.RED_WOOL);
            tag(CCLTags.Items.WOOLS_BLACK).add(Items.BLACK_WOOL);
        }
    }

    private static class Recipes implements DataProvider {

        private final CompletableFuture<HolderLookup.Provider> registries;
        private final PackOutput.PathProvider recipePath;

        public Recipes(CompletableFuture<HolderLookup.Provider> registries, PackOutput output) {
            this.registries = registries;
            this.recipePath = output.createRegistryElementsPathProvider(Registries.RECIPE);
        }

        @Override
        public CompletableFuture<?> run(CachedOutput cache) {
            return registries.thenCompose(lookup -> {
                HolderGetter<Item> items = lookup.lookupOrThrow(Registries.ITEM);
                Map<Identifier, Recipe<?>> recipes = new LinkedHashMap<>();

                recipes.put(modLoc("ender_pouch"), create(ENDER_POUCH.get(), Map.of(
                        'P', Ingredient.of(items.getOrThrow(Tags.Items.ENDER_PEARLS)),
                        'L', Ingredient.of(items.getOrThrow(Tags.Items.LEATHERS)),
                        'B', Ingredient.of(Items.BLAZE_POWDER),
                        'W', Ingredient.of(items.getOrThrow(CCLTags.Items.WOOLS))
                ), "BLB", "LPL", "BWB"));
                recipes.put(modLoc("ender_chest"), create(ENDER_CHEST_ITEM.get(), Map.of(
                        'P', Ingredient.of(items.getOrThrow(Tags.Items.ENDER_PEARLS)),
                        'O', Ingredient.of(items.getOrThrow(Tags.Items.OBSIDIANS)),
                        'C', Ingredient.of(items.getOrThrow(Tags.Items.CHESTS_WOODEN)),
                        'B', Ingredient.of(Items.BLAZE_ROD),
                        'W', Ingredient.of(items.getOrThrow(CCLTags.Items.WOOLS))
                ), "BWB", "OCO", "BPB"));
                recipes.put(modLoc("ender_tank"), create(ENDER_TANK_ITEM.get(), Map.of(
                        'P', Ingredient.of(items.getOrThrow(Tags.Items.ENDER_PEARLS)),
                        'O', Ingredient.of(items.getOrThrow(Tags.Items.OBSIDIANS)),
                        'C', Ingredient.of(Items.CAULDRON),
                        'B', Ingredient.of(Items.BLAZE_ROD),
                        'W', Ingredient.of(items.getOrThrow(CCLTags.Items.WOOLS))
                ), "BWB", "OCO", "BPB"));

                recipes.put(modLoc("recolour_ender_pouch"), new ReColourRecipe(new ItemStackTemplate(ENDER_POUCH.get())));
                recipes.put(modLoc("recolour_ender_chest"), new ReColourRecipe(new ItemStackTemplate(ENDER_CHEST_ITEM.get())));
                recipes.put(modLoc("recolour_ender_tank"), new ReColourRecipe(new ItemStackTemplate(ENDER_TANK_ITEM.get())));

                List<CompletableFuture<?>> futures = new ArrayList<>();
                recipes.forEach((id, recipe) -> futures.add(DataProvider.saveStable(
                        cache,
                        lookup,
                        Recipe.CONDITIONAL_CODEC,
                        Optional.of(new WithConditions<>(List.of(), recipe)),
                        recipePath.json(id)
                )));
                return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]));
            });
        }

        private static Identifier modLoc(String path) {
            return Identifier.fromNamespaceAndPath(MOD_ID, path);
        }

        private static Recipe<?> create(Item result, Map<Character, Ingredient> key, String... pattern) {
            return new CreateRecipe(
                    new Recipe.CommonInfo(true),
                    new CraftingRecipe.CraftingBookInfo(CraftingBookCategory.MISC, ""),
                    ShapedRecipePattern.of(key, pattern),
                    new ItemStackTemplate(result)
            );
        }

        @Override
        public String getName() {
            return MOD_ID + " Recipes.";
        }
    }
}
