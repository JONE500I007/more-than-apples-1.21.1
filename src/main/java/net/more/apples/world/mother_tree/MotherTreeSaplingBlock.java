package net.more.apples.world.mother_tree;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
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
 * <p>One sapling is enough: it grows (by itself or with bone meal) into the giant tree around it. Bone meal can
 * always be used; a sapling with no room above just doesn't grow.
 *
 * <p>A grown tree never breaks your builds: it only replaces air, plants (grass, flowers, vines, ...), snow
 * layers, leaves and dirt/grass blocks, and its wood also logs (see {@link MotherTreeReplace}). (Trees made by world
 * generation may go through the ground, this one can't.)
 */
public class MotherTreeSaplingBlock extends SaplingBlock {
	/**
	 * Free blocks needed straight above the sapling (where the trunk starts). Only that column is checked:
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
		if (hasSpace(level, pos)) {
			grow(level, pos, random);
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
			if (!MotherTreeReplace.isSoft(level.getBlockState(pos.above(y)))) {
				return false;
			}
		}
		return true;
	}

	private void grow(ServerLevel level, BlockPos base, RandomSource random) {
		level.setBlock(base, Blocks.AIR.defaultBlockState(), 2);
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		MotherTreeShape.of(random.nextLong()).forEach((x, y, z, type) -> {
			pos.set(base.getX() + x, base.getY() + y, base.getZ() + z);
			if (level.isOutsideBuildHeight(pos)) {
				return;
			}
			BlockState current = level.getBlockState(pos);
			boolean soft = MotherTreeReplace.isSoft(current);
			if (MotherTreeShape.isVine(type)) {
				BlockState vine = MotherTreeReplace.vine(type);
				if (current.isAir() && vine.canSurvive(level, pos)) {
					level.setBlock(pos, vine, 2);
				}
			} else if (type == MotherTreeShape.WOOD) {
				if (soft || current.is(BlockTags.LOGS)) {          // soft includes dirt and grass blocks
					MotherTreeReplace.set(level, pos, current, MotherTreePiece.WOOD);
				}
			} else if (soft) {
				MotherTreeReplace.set(level, pos, current, MotherTreePiece.LEAVES);
			}
		});
		freePlayers(level, base);
	}

	/** The trunk is wide, so a player standing close would be stuck inside the wood: move them out to the side. */
	private static void freePlayers(ServerLevel level, BlockPos base) {
		for (ServerPlayer player : level.players()) {
			double dx = player.getX() - (base.getX() + 0.5), dz = player.getZ() - (base.getZ() + 0.5);
			if (player.isSpectator() || dx * dx + dz * dz > 40 * 40 || level.noCollision(player)) {
				continue;
			}
			double length = Math.sqrt(dx * dx + dz * dz);
			double ux = length < 0.01 ? 1 : dx / length, uz = length < 0.01 ? 0 : dz / length;
			search:
			for (int step = 1; step <= 40; step++) {
				for (int up = 0; up <= 6; up++) {
					if (level.noCollision(player, player.getBoundingBox().move(ux * step, up, uz * step))) {
						player.teleportTo(player.getX() + ux * step, player.getY() + up, player.getZ() + uz * step);
						break search;
					}
				}
			}
		}
	}
}
