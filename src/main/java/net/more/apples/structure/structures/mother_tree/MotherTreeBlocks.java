package net.more.apples.structure.structures.mother_tree;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.more.apples.block.custom.AncientAppleLeavesBlock;
import net.more.apples.block.wood_type.apple_wood.AppleWoodBlocks;
import net.more.apples.structure.structures.primordial_apple_tree.PrimordialAppleTreeReplace;

/** Places the blocks of a Mother Tree, for world generation and the sapling alike. */
final class MotherTreeBlocks {
	private MotherTreeBlocks() {
	}

	/** All blocks of the tree inside an area at once (world generation). */
	static void place(LevelAccessor level, BlockPos base, MotherTreeShape shape,
			int minX, int minZ, int maxX, int maxZ, int flags) {
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		shape.forEachIn(minX - base.getX(), minZ - base.getZ(), maxX - base.getX(), maxZ - base.getZ(), (x, y, z, type) -> {
			pos.set(base.getX() + x, base.getY() + y, base.getZ() + z);
			if (!level.isOutsideBuildHeight(pos)) {
				place(level, pos, type, flags);
			}
		});
	}

	/** One block of the shape. {@code flags}: the setBlock flags to use. */
	static void place(LevelAccessor level, BlockPos pos, byte type, int flags) {
		BlockState current = level.getBlockState(pos);
		if (type == MotherTreeShape.WOOD) {
			if (PrimordialAppleTreeReplace.isSoft(current) || current.is(BlockTags.LOGS) || isRock(current)) {
				level.setBlock(pos, Blocks.OAK_WOOD.defaultBlockState(), flags);
			}
		} else if (PrimordialAppleTreeReplace.isSoft(current)) {
			// not persistent: they decay when the wood is cut, so each needs its distance to the wood
			level.setBlock(pos, AppleWoodBlocks.MOTHER_TREE_LEAVES.defaultBlockState()
					.setValue(AncientAppleLeavesBlock.DISTANCE, (int) type), flags);
		}
	}

	/** Natural stone and the like. Ores are in none of these, so they stay. */
	private static boolean isRock(BlockState state) {
		return state.is(BlockTags.BASE_STONE_OVERWORLD) || state.is(BlockTags.STONE_ORE_REPLACEABLES)
				|| state.is(BlockTags.DEEPSLATE_ORE_REPLACEABLES) || state.is(BlockTags.TERRACOTTA)
				|| state.is(BlockTags.SAND) || state.is(BlockTags.DRIPSTONE_REPLACEABLE)
				|| state.is(Blocks.CALCITE) || state.is(Blocks.SANDSTONE) || state.is(Blocks.RED_SANDSTONE)
				|| state.is(Blocks.GRAVEL) || state.is(Blocks.CLAY) || state.is(Blocks.MUD)
				|| state.is(Blocks.DRIPSTONE_BLOCK) || state.is(Blocks.SMOOTH_BASALT);
	}
}
