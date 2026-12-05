package net.more.apples.structure.structures.ancient_tree;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.more.apples.block.custom.AncientAppleLeavesBlock;
import net.more.apples.block.wood_type.ancient_apple.AncientAppleWoodBlocks;
import net.more.apples.structure.structures.primordial_apple_tree.PrimordialAppleTreeReplace;

/** Places one block of the shape, for world generation and the sapling alike. Same replace rules as the primordial apple tree. */
final class AncientTreeBlocks {
	/** How far a root on the ground may reach down where the ground falls away. */
	private static final int MAX_ROOT_DROP = 12;

	private AncientTreeBlocks() {
	}

	static void place(LevelAccessor level, BlockPos pos, int relativeY, byte type) {
		BlockState current = level.getBlockState(pos);
		if (!PrimordialAppleTreeReplace.isSoft(current)) {
			return;
		}
		if (!AncientTreeShape.isLog(type)) {
			PrimordialAppleTreeReplace.set(level, pos, current, AncientAppleWoodBlocks.ANCIENT_APPLE_LEAVES.defaultBlockState()
					.setValue(AncientAppleLeavesBlock.DISTANCE, (int) type));
			return;
		}
		Direction.Axis axis = type == AncientTreeShape.LOG_X ? Direction.Axis.X
				: type == AncientTreeShape.LOG_Z ? Direction.Axis.Z : Direction.Axis.Y;
		BlockState log = AncientAppleWoodBlocks.ANCIENT_APPLE_LOG.defaultBlockState();
		PrimordialAppleTreeReplace.set(level, pos, current, log.setValue(RotatedPillarBlock.AXIS, axis));

		if (relativeY == 0) {                        // on a slope: reach down to the ground
			int gap = 0;                             // only if there is ground within reach (no pillars over ravines)
			while (gap <= MAX_ROOT_DROP && level.getBlockState(pos.below(gap + 1)).isAir()) {
				gap++;
			}
			if (gap <= MAX_ROOT_DROP) {
				for (int i = 1; i <= gap; i++) {
					level.setBlock(pos.below(i), log, 2);
				}
			}
		}
	}
}
