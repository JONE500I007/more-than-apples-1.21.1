package net.more.apples.datagen.loot_table.loot_fishing;

import java.util.function.BiConsumer;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.UniformContainerBase;
import net.minecraft.world.level.storage.loot.functions.EnchantWithLevelsFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemDamageFunction;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProviders;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.more.apples.MoreThanApples;

/**
 * What can be fished up. Which of these tables is used is decided in ModFishingChooserProvider.
 */
public final class FishingLoot {
    private FishingLoot() {
    }

    private static final ResourceKey<LootTable> APPLE_FISH = key("apple_biome_fish");
    private static final ResourceKey<LootTable> APPLE_TREASURE = key("apple_biome_treasure");
    private static final ResourceKey<LootTable> NORMAL_FISH = key("normal_fish");
    private static final ResourceKey<LootTable> NORMAL_TREASURE = key("normal_treasure");

    public static void addLoot(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> output, HolderLookup.Provider registries) {
        HolderGetter<Enchantment> enchantments = registries.lookupOrThrow(Registries.ENCHANTMENT);

        // the number after the item is its weight: higher = more often
        output.accept(APPLE_FISH, table(LootPool.lootPool()
                .add(item("minecraft:apple", 60))
                .add(item("minecraft:cod", 50))
                .add(item("minecraft:salmon", 25))
                .add(item("minecraft:tropical_fish", 2))
                .add(item("minecraft:pufferfish", 13))
                .add(item("more-than-apples:green_apple", 18))
                .add(item("more-than-apples:frosty_apple", 18))
                .add(item("more-than-apples:test_apple_sapling", 12))
                .add(item("more-than-apples:test_apple", 16))));

        output.accept(NORMAL_FISH, table(LootPool.lootPool()
                .add(item("minecraft:cod", 60))
                .add(item("minecraft:salmon", 25))
                .add(item("minecraft:tropical_fish", 2))
                .add(item("minecraft:pufferfish", 13))));

        output.accept(APPLE_TREASURE, table(treasure(LootPool.lootPool()
                .add(item("minecraft:golden_apple", 5))
                .add(item("more-than-apples:diamond_apple", 3))
                .add(item("more-than-apples:netherite_apple", 1)), enchantments)));

        output.accept(NORMAL_TREASURE, table(treasure(LootPool.lootPool(), enchantments)));
    }

    /** The treasure both treasure tables have. */
    private static LootPool.Builder treasure(LootPool.Builder pool, HolderGetter<Enchantment> enchantments) {
        return pool
                .add(LootItem.lootTableItem(Items.NAME_TAG))
                .add(LootItem.lootTableItem(Items.SADDLE))
                .add(LootItem.lootTableItem(Items.BOW)
                        .apply(SetItemDamageFunction.setDamage(ContextFloatProviders.between(0.0F, 0.25F)))
                        .apply(EnchantWithLevelsFunction.enchantWithLevels(enchantments, ContextIntProviders.exactly(30))))
                .add(LootItem.lootTableItem(Items.FISHING_ROD)
                        .apply(SetItemDamageFunction.setDamage(ContextFloatProviders.between(0.0F, 0.25F)))
                        .apply(EnchantWithLevelsFunction.enchantWithLevels(enchantments, ContextIntProviders.exactly(30))))
                .add(LootItem.lootTableItem(Items.BOOK)
                        .apply(EnchantWithLevelsFunction.enchantWithLevels(enchantments, ContextIntProviders.exactly(30))))
                .add(LootItem.lootTableItem(Items.NAUTILUS_SHELL));
    }

    private static LootTable.Builder table(LootPool.Builder pool) {
        return LootTable.lootTable().withPool(pool.setRolls(ContextIntProviders.exactly(1)));
    }

    private static UniformContainerBase.Builder<?> item(String id, int weight) {
        Item item = BuiltInRegistries.ITEM.getOptional(Identifier.parse(id)).orElseThrow(() -> new IllegalStateException(id));
        return LootItem.lootTableItem(item).setWeight(weight);
    }

    private static ResourceKey<LootTable> key(String name) {
        return ResourceKey.create(Registries.LOOT_TABLE,
                Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID, "gameplay/fishing/" + name));
    }
}
