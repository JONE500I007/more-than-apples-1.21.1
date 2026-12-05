package net.more.apples.structure.structures.ancient_tree;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.more.apples.structure.growth.TreeGrowth;
import net.more.apples.structure.growth.TreeKind;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockState;
import net.more.apples.structure.structures.primordial_apple_tree.PrimordialAppleTreeReplace;

/** Sapling of the Ancient Apple Tree: grows it a few blocks each tick (see TreeGrowth). */
public class AncientTreeSaplingBlock extends SaplingBlock {
	private static final int NEEDED_SPACE = 12;

	public AncientTreeSaplingBlock(Properties properties) {
		super(TreeGrower.OAK, properties);   // not used: see advanceTree
	}

	@Override
	public void advanceTree(ServerLevel level, BlockPos pos, BlockState state, RandomSource random) {
		if (!state.is(this)) {
			return;
		}
		if (state.getValue(STAGE) == 0) {
			level.setBlock(pos, state.cycle(STAGE), 4);
			return;
		}
		for (int y = 1; y <= NEEDED_SPACE; y++) {
			if (!PrimordialAppleTreeReplace.isSoft(level.getBlockState(pos.above(y)))) {
				return;
			}
		}
		grow(level, pos, random.nextLong());
	}

	@Override
	public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, BonemealSource source) {
		return true;
	}

	/** Starts the tree where {@code base} is; it grows over some seconds. */
	public static void grow(ServerLevel level, BlockPos base, long seed) {
		level.setBlock(base, Blocks.AIR.defaultBlockState(), 2);
		TreeGrowth.start(level, TreeKind.ANCIENT, base, seed, 0);
	}
}
