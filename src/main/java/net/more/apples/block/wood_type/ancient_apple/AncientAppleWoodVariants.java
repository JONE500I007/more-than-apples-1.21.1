package net.more.apples.block.wood_type.ancient_apple;

import net.minecraft.world.level.block.Block;
import net.more.apples.MoreThanApples;
import net.wooden.api.wood.WoodSet;

import static net.more.apples.block.wood_type.helper.WoodVariantHelper.*;

public class AncientAppleWoodVariants {
    public static final Block ANCIENT_APPLE_STAIRS = stairs("ancient_apple_stairs", AncientAppleWoodBlocks.ANCIENT_APPLE_PLANKS);
    public static final Block ANCIENT_APPLE_SLAB = slab("ancient_apple_slab");
    public static final Block ANCIENT_APPLE_BUTTON = button("ancient_apple_button");
    public static final Block ANCIENT_APPLE_PRESSURE_PLATE = pressurePlate("ancient_apple_pressure_plate");
    public static final Block ANCIENT_APPLE_FENCE = fence("ancient_apple_fence");
    public static final Block ANCIENT_APPLE_FENCE_GATE = fenceGate("ancient_apple_fence_gate");
    public static final Block ANCIENT_APPLE_DOOR = door("ancient_apple_door");
    public static final Block ANCIENT_APPLE_TRAPDOOR = trapdoor("ancient_apple_trapdoor");

    public static final WoodSet ANCIENT_APPLE_WOOD_SET = woodSet("ancient_apple",
            AncientAppleWoodBlocks.ANCIENT_APPLE_PLANKS, AncientAppleWoodBlocks.STRIPPED_ANCIENT_APPLE_LOG);
    public static final Block ANCIENT_APPLE_STANDING_SIGN = ANCIENT_APPLE_WOOD_SET.getSign();
    public static final Block ANCIENT_APPLE_WALL_SIGN = ANCIENT_APPLE_WOOD_SET.getWallSign();
    public static final Block ANCIENT_APPLE_HANGING_SIGN_BLOCK = ANCIENT_APPLE_WOOD_SET.getHangingSign();
    public static final Block ANCIENT_APPLE_WALL_HANGING_SIGN = ANCIENT_APPLE_WOOD_SET.getWallHangingSign();
    public static final Block ANCIENT_APPLE_SHELF = ANCIENT_APPLE_WOOD_SET.getShelf();

    public static void registerAppleWoodBlock() {
        MoreThanApples.LOGGER.info("Registering Mod Blocks " + MoreThanApples.MOD_ID);
    }
}
