package net.more.apples.block.wood_type.helper;

import java.util.function.Function;

import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.wooden.api.wood.WoodSet;

import static net.more.apples.block.wood_type.helper.WoodBlockHelper.*;

/** The blocks made from planks. Each method takes the block's full name, for example "apple_stairs". */
public final class WoodVariantHelper {
    private WoodVariantHelper() {
    }

    public static Block stairs(String name, Block planks) {
        return wooden(name, properties -> new StairBlock(planks.defaultBlockState(), properties), blank(name));
    }

    public static Block slab(String name) {
        return wooden(name, SlabBlock::new, blank(name));
    }

    public static Block fence(String name) {
        return wooden(name, FenceBlock::new, blank(name));
    }

    public static Block fenceGate(String name) {
        return wooden(name, properties -> new FenceGateBlock(WoodType.OAK, properties), blank(name));
    }

    public static Block door(String name) {
        return wooden(name, properties -> new DoorBlock(BlockSetType.OAK, properties), blank(name).noOcclusion());
    }

    public static Block trapdoor(String name) {
        return wooden(name, properties -> new TrapDoorBlock(BlockSetType.OAK, properties), blank(name).noOcclusion());
    }

    public static Block button(String name) {
        return register(name, properties -> new ButtonBlock(BlockSetType.OAK, 30, properties),
                blank(name).noCollision().strength(0.5f).sound(SoundType.WOOD));
    }

    public static Block pressurePlate(String name) {
        return register(name, properties -> new PressurePlateBlock(BlockSetType.OAK, properties),
                blank(name).strength(0.5f).sound(SoundType.WOOD));
    }

    /**
     * Sign, hanging sign, boat, chest boat and shelf, made by JONE500 Wooden API.
     * {@code signIds} keeps the old block ids, so signs placed in older worlds don't disappear.
     * {@code noCreativeTabs}: More Than Apples adds these items to the creative tabs itself (CreativeModeItemTabs).
     */
    public static WoodSet woodSet(String wood, Block planks, Block strippedLog) {
        return WoodSet.builder(id(wood))
                .planks(planks)
                .strippedLog(strippedLog)
                .signIds(id(wood + "_standing_sign"), id(wood + "_wall_sign"))
                .hangingSigns()
                .boats()
                .shelf()
                .noCreativeTabs()
                .register();
    }

    /** As strong as planks, with wood sounds. */
    private static Block wooden(String name, Function<BlockBehaviour.Properties, Block> factory,
                                BlockBehaviour.Properties properties) {
        return register(name, factory, properties.strength(2.0f, 3.0f).sound(SoundType.WOOD));
    }
}
