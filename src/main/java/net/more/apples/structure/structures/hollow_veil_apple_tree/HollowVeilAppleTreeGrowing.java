package net.more.apples.structure.structures.hollow_veil_apple_tree;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.more.apples.structure.growth.GrowingTree;
import net.more.apples.structure.growth.PartBuilder;

/** How a planted Hollow Veil Apple Tree grows: the wood from the bottom up, then the leaves from the bottom up. */
public class HollowVeilAppleTreeGrowing implements GrowingTree {
	@Override
	public int blocksPerTick() {
		return 500;
	}

	@Override
	public int parts() {
		return 1;
	}

	@Override
	public Part part(long seed, BlockPos base, int heightLimit, int index) {
		List<int[]> all = new ArrayList<>();
		HollowVeilAppleTreeShape.of(seed).forEach((x, y, z, type) -> all.add(new int[] {x, y, z, type}));
		all.sort(Comparator.<int[]>comparingInt(b -> b[3] == HollowVeilAppleTreeShape.WOOD ? 0 : 1).thenComparingInt(b -> b[1]));
		PartBuilder blocks = new PartBuilder();
		all.forEach(b -> blocks.add(b[0], b[1], b[2], (byte) b[3]));
		return blocks.build();
	}

	@Override
	public boolean place(ServerLevel level, long seed, BlockPos base, int heightLimit, Part part, int i, BlockPos pos) {
		return HollowVeilAppleTreeBlocks.place(level, pos, part.y()[i], part.type()[i]);
	}
}
