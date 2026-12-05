package net.more.apples.structure.structures.primordial_apple_tree;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.state.BlockState;
import net.more.apples.structure.growth.GrowingTree;
import net.more.apples.structure.growth.PartBuilder;

/** How a planted Primordial Apple Tree grows: the wood from the bottom up, then the leaves from the bottom up, then vines. */
public class PrimordialAppleTreeGrowing implements GrowingTree {
	private record Block(int x, int y, int z, byte type, int group) {
	}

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
		PrimordialAppleTreeShape shape = PrimordialAppleTreeShape.of(seed);
		List<Block> all = new ArrayList<>();
		shape.forEach((x, y, z, type) -> all.add(new Block(x, y, z, type,
				PrimordialAppleTreeShape.isVine(type) ? 2 : type == PrimordialAppleTreeShape.WOOD ? 0 : 1)));
		// vines stay in their own order (a strand grows downwards: each vine needs the one above it)
		all.sort(Comparator.comparingInt(Block::group).thenComparingInt(b -> b.group == 2 ? 0 : b.y));
		PartBuilder blocks = new PartBuilder();
		all.forEach(b -> blocks.add(b.x, b.y, b.z, b.type));
		return blocks.build();
	}

	@Override
	public boolean place(ServerLevel level, long seed, BlockPos base, int heightLimit, Part part, int i, BlockPos pos) {
		byte type = part.type()[i];
		BlockState current = level.getBlockState(pos);
		boolean soft = PrimordialAppleTreeReplace.isSoft(current);
		if (PrimordialAppleTreeShape.isVine(type)) {
			BlockState vine = PrimordialAppleTreeReplace.vine(type);
			if (current.isAir() && vine.canSurvive(level, pos)) {
				level.setBlock(pos, vine, 2);
			}
		} else if (type == PrimordialAppleTreeShape.WOOD) {
			if (soft || current.is(BlockTags.LOGS)) {          // soft includes dirt and grass blocks
				PrimordialAppleTreeReplace.set(level, pos, current, PrimordialAppleTreePiece.WOOD);
			}
		} else if (soft) {
			PrimordialAppleTreeReplace.set(level, pos, current, PrimordialAppleTreePiece.leaf(
					PrimordialAppleTreeShape.of(seed), part.x()[i], part.y()[i], part.z()[i]));
		}
		return true;
	}
}
