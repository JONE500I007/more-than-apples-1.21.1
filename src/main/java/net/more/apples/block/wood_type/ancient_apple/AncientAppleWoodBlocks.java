package net.more.apples.block.wood_type.ancient_apple;

import java.util.List;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.component.SuspiciousStewEffects;
import net.minecraft.world.level.block.*;
import net.more.apples.MoreThanApples;
import net.more.apples.block.custom.AppleLeavesBlock;
import net.more.apples.world.tree.ModSaplingGenerators;
import net.more.apples.structure.structures.ancient_tree.AncientTreeSaplingBlock;
import net.more.apples.world.tree.custom.ancient_apple.custom.AncientAppleTreeGeneratorBlock;

import static net.more.apples.block.wood_type.helper.WoodBlockHelper.*;

public class AncientAppleWoodBlocks {
    public static final Block ANCIENT_APPLE_LOG = log("ancient_apple_log", Blocks.OAK_LOG);
    public static final Block ANCIENT_APPLE_WOOD = log("ancient_apple_wood", Blocks.OAK_WOOD);
    public static final Block STRIPPED_ANCIENT_APPLE_LOG = log("stripped_ancient_apple_log", Blocks.STRIPPED_OAK_LOG);
    public static final Block STRIPPED_ANCIENT_APPLE_WOOD = log("stripped_ancient_apple_wood", Blocks.STRIPPED_OAK_WOOD);
    public static final Block ANCIENT_APPLE_PLANKS = planks("ancient_apple_planks");

    public static final Block ANCIENT_APPLE_LEAVES = register("ancient_apple_leaves",
            properties -> new AppleLeavesBlock(0.02f,
                    ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, 0x77AB2F), properties),
            copy("ancient_apple_leaves", Blocks.OAK_LEAVES));
    public static final Block ANCIENT_APPLE_SAPLING = register("ancient_apple_sapling",
            AncientTreeSaplingBlock::new, copy("ancient_apple_sapling", Blocks.OAK_SAPLING));
    public static final Block ANCIENT_APPLE_SAPLING2 = sapling("ancient_apple_sapling2", ModSaplingGenerators.ANCIENT_APPLE2);

    public static final Block APPLE_BLOSSOMV2 = register("apple_blossomv2",
            properties -> new FlowerBlock(MobEffects.SLOW_FALLING, 2, properties),
            copy("apple_blossomv2", Blocks.DANDELION));
    public static final Block APPLE_BLOSSOM = register("apple_blossom",
            properties -> new FlowerBlock(new SuspiciousStewEffects(List.of()), properties),
            copy("apple_blossom", Blocks.DANDELION).noOcclusion().noCollision());
    public static final Block POTTED_APPLE_BLOSSOM = registerWithoutItem("potted_apple_blossom",
            properties -> new FlowerPotBlock(APPLE_BLOSSOM, properties),
            copy("potted_apple_blossom", Blocks.POTTED_DANDELION).noOcclusion());

    public static final Block APPLE_LEAF_LITTER = register("apple_leaf_litter",
            LeafLitterBlock::new, copy("apple_leaf_litter", Blocks.LEAF_LITTER));

    public static final Block ANCIENT_APPLE_TREE_GENERATOR = registerWithoutItem("ancient_apple_tree_generator",
            AncientAppleTreeGeneratorBlock::new,
            copy("ancient_apple_tree_generator", Blocks.AIR)
                    .noOcclusion()
                    .noCollision()
                    .isSuffocating((state, level, pos) -> false)
                    .isViewBlocking((state, level, pos, aabb) -> false));

    public static void registerAppleWoodBlock() {
        MoreThanApples.LOGGER.info("Registering Mod Blocks " + MoreThanApples.MOD_ID);
    }
}
