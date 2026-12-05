package net.more.apples.structure.structures.mother_apple_tree;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.more.apples.structure.growth.GrowingTree;
import net.more.apples.structure.growth.PartBuilder;
import net.more.apples.structure.growth.TreeGrowth;

/**
 * How a planted Mother Apple Tree grows: first all its wood, then all its leaves, each from the bottom up in layers 8 blocks
 * high (wood: the deepest roots first, then the trunk, then the branches). Each layer goes over all chunks the tree
 * reaches.
 */
public class MotherAppleTreeGrowing implements GrowingTree, TreeGrowth.ChunkParts {
	private static final int LAYER = 8;
	/** Lower than any root, relative to the sapling. */
	private static final int LOWEST = -160;
	private static final int LAYERS = (MotherAppleTreeShape.MAX_HEIGHT - LOWEST) / LAYER + 1;
	/** Chunks each side of the middle one. */
	private static final int CHUNKS = (MotherAppleTreeShape.MAX_REACH >> 4) + 1;
	private static final int SIDE = CHUNKS * 2 + 1;

	@Override
	public int blocksPerTick() {
		return 2500;
	}

	@Override
	public int parts() {
		return 2 * LAYERS * SIDE * SIDE;                 // the wood, then the leaves
	}

	@Override
	public int partsPerChunk() {
		return 1;
	}

	@Override
	public ChunkPos chunkOf(BlockPos base, int part) {
		int chunk = part % (SIDE * SIDE);
		return new ChunkPos((base.getX() >> 4) - CHUNKS + chunk % SIDE, (base.getZ() >> 4) - CHUNKS + chunk / SIDE);
	}

	@Override
	public boolean hasBlocks(long seed, BlockPos base, int heightLimit, int index, int minY, int maxY) {
		int bottom = base.getY() + lowestY(index);
		if (bottom + LAYER - 1 < minY || bottom > maxY) {
			return false;                                    // the whole layer is outside the world
		}
		ChunkPos chunk = chunkOf(base, index);
		int x = chunk.getMinBlockX() - base.getX(), z = chunk.getMinBlockZ() - base.getZ();
		int y = lowestY(index);
		return MotherAppleTreeShape.of(seed, heightLimit).mayHaveBlocks(x, z, x + 15, z + 15, y, y + LAYER - 1, isWood(index));
	}

	@Override
	public boolean ready(long seed, int heightLimit, int index) {
		// started with the first tick (also after loading a world), needed once the leaves begin
		boolean done = MotherAppleTreeShape.of(seed, heightLimit).startLeaves();
		return isWood(index) || done;
	}

	@Override
	public void finished(long seed, int heightLimit) {
		MotherAppleTreeShape.of(seed, heightLimit).releaseLeaves();
	}

	@Override
	public Part part(long seed, BlockPos base, int heightLimit, int index) {
		ChunkPos chunk = chunkOf(base, index);
		int x = chunk.getMinBlockX() - base.getX(), z = chunk.getMinBlockZ() - base.getZ();
		int y = lowestY(index);
		MotherAppleTreeShape shape = MotherAppleTreeShape.of(seed, heightLimit);
		PartBuilder blocks = new PartBuilder();
		if (isWood(index)) {
			shape.forEachWoodIn(x, z, x + 15, z + 15, y, y + LAYER - 1, blocks::add);
		} else {
			shape.forEachIn(x, z, x + 15, z + 15, y, y + LAYER - 1, (bx, by, bz, type) -> {
				if (type != MotherAppleTreeShape.WOOD) {
					blocks.add(bx, by, bz, type);
				}
			});
		}
		return blocks.build();
	}

	/** The first half of the parts is the wood, the second the leaves. */
	private static boolean isWood(int index) {
		return index / (SIDE * SIDE) < LAYERS;
	}

	private static int lowestY(int index) {
		return LOWEST + index / (SIDE * SIDE) % LAYERS * LAYER;
	}

	@Override
	public boolean place(ServerLevel level, long seed, BlockPos base, int heightLimit, Part part, int i, BlockPos pos) {
		// no neighbour updates: they would take far too long for this many blocks
		return MotherAppleTreeBlocks.place(level, pos, part.type()[i], Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
	}
}
