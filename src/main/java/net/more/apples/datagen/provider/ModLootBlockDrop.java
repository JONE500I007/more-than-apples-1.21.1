package net.more.apples.datagen.provider;

import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.storage.loot.entries.TagEntry;
import net.minecraft.world.level.storage.loot.predicates.BonusLevelTableCondition;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.more.apples.util.ModTags;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.more.apples.datagen.loot_table.loot_blockdrop.AncientAppleBlockDrop;
import net.more.apples.datagen.loot_table.loot_blockdrop.AppleLootBlockDrop;
import net.more.apples.datagen.loot_table.loot_blockdrop.FrostyLootBlockDrop;
import net.more.apples.datagen.loot_table.loot_blockdrop.TestAppleLootBlockDrop;

import java.util.concurrent.CompletableFuture;

public class ModLootBlockDrop extends FabricBlockLootSubProvider {
    public ModLootBlockDrop(FabricPackOutput dataOutput, CompletableFuture<HolderLookup.Provider> registryLookup) {
        super(dataOutput, registryLookup);
    }

    @Override
    public void generate() {
        AppleLootBlockDrop.addLoot(this);
        TestAppleLootBlockDrop.addLoot(this);
        FrostyLootBlockDrop.addLoot(this);
        AncientAppleBlockDrop.addLoot(this);
    }

    /**
     * Leaves that drop any apple of the tag all_apple (each as likely as the others) at oak leaves' apple chance,
     * and sticks like other leaves. No sapling. Silk touch or shears give the leaves themselves.
     */
    public void addAnyAppleLeaves(Block leaves) {
        add(leaves, createSilkTouchOrShearsDispatchTable(leaves,
                TagEntry.expandTag(items.getOrThrow(ModTags.Items.ALL_APPLE))
                        .when(BonusLevelTableCondition.bonusLevelFlatChance(enchantments.getOrThrow(Enchantments.FORTUNE),
                                0.005F, 0.0055555557F, 0.00625F, 0.008333334F, 0.025F)))
                .withPool(LootPool.lootPool()
                        .setRolls(ContextIntProviders.exactly(1))
                        .when(doesNotHaveShearsOrSilkTouch())
                        .add(LootItem.lootTableItem(Items.STICK)
                                .apply(SetItemCountFunction.setCount(ContextIntProviders.between(1, 2)))
                                .when(BonusLevelTableCondition.bonusLevelFlatChance(enchantments.getOrThrow(Enchantments.FORTUNE),
                                        0.02F, 0.022222223F, 0.025F, 0.033333335F, 0.1F)))));
    }

    /** Drops like vanilla oak leaves. */
    public void addOakLikeLeaves(Block leaves) {
        add(leaves, createOakLeavesDrops(leaves, Blocks.OAK_SAPLING, NORMAL_LEAVES_SAPLING_CHANCES));
    }

    public void drop(Block block) {
        dropSelf(block);
    }

    public void addSlabLoot(Block slab) {
        add(slab, createSlabItemTable(slab));
    }

    public void addDoorLoot(Block door) {
        add(door, createDoorTable(door));
    }
}