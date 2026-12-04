package net.more.apples.world.mother_tree;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import org.jspecify.annotations.Nullable;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Sapling of the Mother of Apple Trees.
 *
 * <p>Like the big vanilla trees (dark oak, giant jungle tree) it needs <b>four saplings in a 2x2 square</b>. When
 * one of them grows (by itself or with bone meal), the tree grows from the middle of the square. Bone meal can
 * always be used; a single sapling, or one with no room above, just doesn't grow.
 *
 * <p>A grown tree never breaks your builds: it only replaces air, plants (grass, flowers, vines, ...), snow
 * layers, leaves and dirt/grass blocks, and its wood also logs (see {@link MotherTreeReplace}). (Trees made by world
 * generation may go through the ground, this one can't.)
 */
public class MotherTreeSaplingBlock extends SaplingBlock {
	/**
	 * Free blocks needed straight above the 2x2 saplings (where the trunk starts). Only the square itself is checked:
	 * a hill, a wall or another tree right next to it doesn't stop the tree (the tree just doesn't replace them).
	 */
	private static final int NEEDED_SPACE = 12;

	public MotherTreeSaplingBlock(Properties properties) {
		super(TreeGrower.OAK, properties);   // not used: advanceTree below grows the giant tree instead
	}

	@Override
	public void advanceTree(ServerLevel level, BlockPos pos, BlockState state, RandomSource random) {
		if (!state.is(this)) {
			return;
		}
		if (state.getValue(STAGE) == 0) {
			level.setBlock(pos, state.cycle(STAGE), 4);   // first step, like vanilla
			return;
		}
		BlockPos corner = findSquare(level, pos);
		if (corner != null) {
			grow(level, corner, random);
		}
	}

	/**
	 * Bone meal can always be used, like on vanilla saplings: it is used up and shows its particles, and the tree
	 * only grows when four saplings stand in a 2x2 square with room above (see {@link #advanceTree}).
	 * (Vanilla's check would ask the oak tree, which we only pass to the constructor as a placeholder.)
	 */
	@Override
	public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, BonemealSource source) {
		return true;
	}

	/** The north-west corner of a complete 2x2 square of these saplings around {@code pos} with room above, or null. */
	private @Nullable BlockPos findSquare(ServerLevel level, BlockPos pos) {
		for (int dx = 0; dx >= -1; dx--) {
			for (int dz = 0; dz >= -1; dz--) {
				BlockPos corner = pos.offset(dx, 0, dz);
				if (isSquare(level, corner) && hasSpace(level, corner)) {
					return corner;
				}
			}
		}
		return null;
	}

	private boolean isSquare(ServerLevel level, BlockPos corner) {
		return level.getBlockState(corner).is(this) && level.getBlockState(corner.east()).is(this)
				&& level.getBlockState(corner.south()).is(this) && level.getBlockState(corner.south().east()).is(this);
	}

	private static boolean hasSpace(ServerLevel level, BlockPos corner) {
		for (int y = 1; y <= NEEDED_SPACE; y++) {
			for (int x = 0; x <= 1; x++) {
				for (int z = 0; z <= 1; z++) {
					BlockState state = level.getBlockState(corner.offset(x, y, z));
					if (!MotherTreeReplace.isSoft(state)) {
						return false;
					}
				}
			}
		}
		return true;
	}

	private void grow(ServerLevel level, BlockPos corner, RandomSource random) {
		BlockPos base = corner.offset(1, 0, 1);              // the middle of the 2x2 square
		for (BlockPos sapling : new BlockPos[] {corner, corner.east(), corner.south(), corner.south().east()}) {
			level.setBlock(sapling, Blocks.AIR.defaultBlockState(), 2);
		}
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		MotherTreeShape.of(random.nextLong()).forEach((x, y, z, type) -> {
			pos.set(base.getX() + x, base.getY() + y, base.getZ() + z);
			if (level.isOutsideBuildHeight(pos)) {
				return;
			}
			BlockState current = level.getBlockState(pos);
			boolean soft = MotherTreeReplace.isSoft(current);
			if (type == MotherTreeShape.WOOD) {
				if (soft || current.is(BlockTags.LOGS)) {          // soft includes dirt and grass blocks
					MotherTreeReplace.set(level, pos, current, MotherTreePiece.WOOD);
				}
			} else if (soft) {
				MotherTreeReplace.set(level, pos, current, MotherTreePiece.LEAVES);
			}
		});
	}
}
