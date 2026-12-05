package net.more.apples.world.tree.custom.ancient_apple.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.more.apples.structure.structures.ancient_tree.AncientTreeSaplingBlock;

/**
 * No longer used for new trees (see AncientTreeSaplingBlock and the structure). Kept so that a generator block left
 * in an older world still becomes a tree: it grows it once and disappears.
 */
public class AncientAppleTreeGeneratorBlockEntity extends BlockEntity {
    public AncientAppleTreeGeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(AncientBlockEntities.ANCIENT_APPLE_TREE_GENERATOR, pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, AncientAppleTreeGeneratorBlockEntity entity) {
        if (level instanceof ServerLevel serverLevel) {
            AncientTreeSaplingBlock.grow(serverLevel, pos, serverLevel.getRandom().nextLong());
        }
    }
}
