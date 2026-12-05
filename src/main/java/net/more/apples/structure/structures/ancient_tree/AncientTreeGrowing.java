package net.more.apples.structure.structures.ancient_tree;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.more.apples.structure.growth.GrowingTree;
import net.more.apples.structure.growth.PartBuilder;

/** How a planted Ancient Apple Tree grows: the logs from the bottom up, then the leaves from the bottom up. */
public class AncientTreeGrowing implements GrowingTree {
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
		PartBuilder blocks = new PartBuilder();
		List<int[]> all = new ArrayList<>();
		AncientTreeShape.of(seed).forEach((x, y, z, type) -> all.add(new int[] {x, y, z, type}));
		all.sort(Comparator.<int[]>comparingInt(b -> AncientTreeShape.isLog((byte) b[3]) ? 0 : 1).thenComparingInt(b -> b[1]));
		all.forEach(b -> blocks.add(b[0], b[1], b[2], (byte) b[3]));
		return blocks.build();
	}

	@Override
	public boolean place(ServerLevel level, long seed, BlockPos base, int heightLimit, Part part, int i, BlockPos pos) {
		AncientTreeBlocks.place(level, pos, part.y()[i], part.type()[i]);
		return true;
	}
}
