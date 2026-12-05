package net.more.apples.structure.structures.mother_apple_tree;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.Heightmap;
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

/** One sapling grows a Mother Apple Tree, over some seconds (see {@link TreeGrowth}). */
public class MotherAppleTreeSaplingBlock extends SaplingBlock {
	private static final int NEEDED_SPACE = 12;

	public MotherAppleTreeSaplingBlock(Properties properties) {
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
		int heightLimit = level.getMaxY() - pos.getY() - 1;
		if (heightLimit < MotherAppleTreeShape.MIN_HEIGHT) {
			return;                                  // too high up: no room for the smallest tree
		}
		for (int y = 1; y <= NEEDED_SPACE; y++) {
			if (!PrimordialAppleTreeReplace.isSoft(level.getBlockState(pos.above(y)))) {
				return;
			}
		}
		level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
		long seed = random.nextLong();
		int limit = Math.min(heightLimit, MotherAppleTreeShape.MAX_HEIGHT);
		movePlayersAway(level, pos, MotherAppleTreeShape.of(seed, limit));
		TreeGrowth.start(level, TreeKind.MOTHER, pos, seed, limit);
	}

	@Override
	public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, BonemealSource source) {
		return true;
	}

	/** Players near the trunk would be buried: they are put on the ground just outside it, before it grows. */
	private static void movePlayersAway(ServerLevel level, BlockPos base, MotherAppleTreeShape shape) {
		double radius = shape.trunkWidth() / 2 * 1.2 + 8;
		for (ServerPlayer player : level.players()) {
			double dx = player.getX() - base.getX(), dz = player.getZ() - base.getZ();
			double distance = Math.hypot(dx, dz);
			if (player.isSpectator() || distance >= radius) {
				continue;
			}
			double ux = distance < 0.01 ? 1 : dx / distance, uz = distance < 0.01 ? 0 : dz / distance;
			double x = base.getX() + ux * radius, z = base.getZ() + uz * radius;
			int blockX = (int) Math.floor(x), blockZ = (int) Math.floor(z);
			level.getChunk(blockX >> 4, blockZ >> 4);
			player.teleportTo(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, blockX, blockZ), z);
			player.resetFallDistance();
		}
	}
}
