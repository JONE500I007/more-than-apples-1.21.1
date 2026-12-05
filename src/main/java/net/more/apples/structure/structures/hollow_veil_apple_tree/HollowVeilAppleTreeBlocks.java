package net.more.apples.structure.structures.hollow_veil_apple_tree;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.more.apples.block.custom.AncientAppleLeavesBlock;
import net.more.apples.block.wood_type.apple_wood.AppleWoodBlocks;
import net.more.apples.structure.structures.primordial_apple_tree.PrimordialAppleTreeReplace;

/** Places one block of the shape, for world generation and the sapling alike. */
final class HollowVeilAppleTreeBlocks {
	/** How far the foot may reach down where the ground falls away. */
	private static final int MAX_FOOT_DROP = 12;

	private HollowVeilAppleTreeBlocks() {
	}

	static boolean place(LevelAccessor level, BlockPos pos, int relativeY, byte type) {
		BlockState current = level.getBlockState(pos);
		boolean soft = PrimordialAppleTreeReplace.isSoft(current);
		if (type != HollowVeilAppleTreeShape.WOOD) {
			if (soft) {
				PrimordialAppleTreeReplace.set(level, pos, current, AppleWoodBlocks.HOLLOW_VEIL_APPLE_LEAVES.defaultBlockState()
						.setValue(AncientAppleLeavesBlock.DISTANCE, (int) type));
			}
			return soft;
		}
		if (!soft && !current.is(BlockTags.LOGS)) {
			return false;
		}
		BlockState wood = Blocks.OAK_WOOD.defaultBlockState();
		PrimordialAppleTreeReplace.set(level, pos, current, wood);
		if (relativeY == 0) {                        // on a slope: reach down to the ground
			int gap = 0;                             // only if there is ground within reach (no pillars over ravines)
			while (gap <= MAX_FOOT_DROP && level.getBlockState(pos.below(gap + 1)).isAir()) {
				gap++;
			}
			if (gap <= MAX_FOOT_DROP) {
				for (int i = 1; i <= gap; i++) {
					level.setBlock(pos.below(i), wood, 2);
				}
			}
		}
		return true;
	}
}
