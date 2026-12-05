package net.more.apples.structure.structures.primordial_apple_tree;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.more.apples.structure.growth.TreeGrowth;
import net.more.apples.structure.growth.TreeKind;
import net.minecraft.util.RandomSource;
import org.jspecify.annotations.Nullable;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Sapling of the Primordial Apple Tree.
 *
 * <p>One sapling is enough: it grows (by itself or with bone meal) into the giant tree around it. Bone meal can
 * always be used; a sapling with no room above just doesn't grow.
 *
 * <p>A grown tree never breaks your builds: it only replaces air, plants (grass, flowers, vines, ...), snow
 * layers, leaves and dirt/grass blocks, and its wood also logs (see {@link PrimordialAppleTreeReplace}). (Trees made by world
 * generation may go through the ground, this one can't.)
 */
public class PrimordialAppleTreeSaplingBlock extends SaplingBlock {
	/**
	 * Free blocks needed straight above the sapling (where the trunk starts). Only that column is checked:
	 * a hill, a wall or another tree right next to it doesn't stop the tree (the tree just doesn't replace them).
	 */
	private static final int NEEDED_SPACE = 12;

	public PrimordialAppleTreeSaplingBlock(Properties properties) {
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
		if (hasSpace(level, pos)) {
			level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
			TreeGrowth.start(level, TreeKind.PRIMORDIAL, pos, random.nextLong(), 0);      // grows over some seconds
		}
	}

	/**
	 * Bone meal can always be used, like on vanilla saplings: it is used up and shows its particles, and the tree
	 * only grows when there is room above (see {@link #advanceTree}).
	 * (Vanilla's check would ask the oak tree, which we only pass to the constructor as a placeholder.)
	 */
	@Override
	public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, BonemealSource source) {
		return true;
	}

	private static boolean hasSpace(ServerLevel level, BlockPos pos) {
		for (int y = 1; y <= NEEDED_SPACE; y++) {
			if (!PrimordialAppleTreeReplace.isSoft(level.getBlockState(pos.above(y)))) {
				return false;
			}
		}
		return true;
	}
}
