package net.more.apples.block.wood_type.helper;

import java.util.function.Function;

import net.minecraft.core.Registry;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.sounds.AmbientLeavesBlockSoundPlayer;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.more.apples.MoreThanApples;

/** Registering blocks, and the blocks every wood type has (log, planks, leaves, sapling). */
public final class WoodBlockHelper {
    private WoodBlockHelper() {
    }

    public static Identifier id(String name) {
        return Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID, name);
    }

    /** Properties copied from a vanilla block, with this block's id. */
    public static BlockBehaviour.Properties copy(String name, Block base) {
        return BlockBehaviour.Properties.ofFullCopy(base).setId(ResourceKey.create(Registries.BLOCK, id(name)));
    }

    /** Empty properties with this block's id. */
    public static BlockBehaviour.Properties blank(String name) {
        return BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, id(name)));
    }

    /** Registers a block and its item. */
    public static Block register(String name, Function<BlockBehaviour.Properties, Block> factory,
                                 BlockBehaviour.Properties properties) {
        Block block = factory.apply(properties);
        Registry.register(BuiltInRegistries.ITEM, id(name),
                new BlockItem(block, new Item.Properties().useBlockDescriptionPrefix()
                        .setId(ResourceKey.create(Registries.ITEM, id(name)))));
        return Registry.register(BuiltInRegistries.BLOCK, id(name), block);
    }

    public static Block registerWithoutItem(String name, Function<BlockBehaviour.Properties, Block> factory,
                                            BlockBehaviour.Properties properties) {
        return Registry.register(BuiltInRegistries.BLOCK, id(name), factory.apply(properties));
    }

    /** Logs and wood, also the stripped ones. */
    public static Block log(String name, Block base) {
        return register(name, RotatedPillarBlock::new, copy(name, base));
    }

    public static Block planks(String name) {
        return register(name, Block::new, copy(name, Blocks.OAK_PLANKS));
    }

    /** Leaves that drop particles of the given color. */
    public static Block leaves(String name, int color) {
        return register(name, properties -> new UntintedParticleLeavesBlock(
                0.02f, ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, color),
                AmbientLeavesBlockSoundPlayer.noAmbientSound(), properties), copy(name, Blocks.OAK_LEAVES));
    }

    public static Block sapling(String name, TreeGrower grower) {
        return register(name, properties -> new SaplingBlock(grower, properties), copy(name, Blocks.OAK_SAPLING));
    }
}
