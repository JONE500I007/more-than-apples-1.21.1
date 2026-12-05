package net.more.apples.structure.growth;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

/**
 * A kind of tree that grows a few blocks each tick (see {@link TreeGrowth}). Its blocks are handed out in parts,
 * always in the same order for the same seed, so growing can stop and go on later.
 */
public interface GrowingTree {
	/** Blocks of one part, positions relative to the sapling. */
	record Part(int[] x, int[] y, int[] z, byte[] type) {
		public int size() {
			return type.length;
		}
	}

	/** The most blocks placed each tick. */
	int blocksPerTick();

	int parts();

	Part part(long seed, BlockPos base, int heightLimit, int index);

	/**
	 * False for a part without any block between the world's bottom ({@code minY}) and top ({@code maxY}): it is
	 * skipped, and its chunk isn't loaded for it.
	 */
	default boolean hasBlocks(long seed, BlockPos base, int heightLimit, int index, int minY, int maxY) {
		return true;
	}

	/**
	 * Whether this part can be worked out now without holding up the game. Called every tick before {@link #part};
	 * also the place to start slow work on another thread.
	 */
	default boolean ready(long seed, int heightLimit, int index) {
		return true;
	}

	/** The tree is done: let go of what was kept for it. */
	default void finished(long seed, int heightLimit) {
	}

	/** Places one block of a part, if the world allows it there. False if nothing was placed. */
	boolean place(ServerLevel level, long seed, BlockPos base, int heightLimit, Part part, int i, BlockPos pos);
}
