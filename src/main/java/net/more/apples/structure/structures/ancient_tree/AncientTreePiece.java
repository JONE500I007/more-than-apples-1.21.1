package net.more.apples.structure.structures.ancient_tree;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.more.apples.structure.custom.ModStructureTypes;

/** One Ancient Apple Tree in the world. Each chunk it reaches places its own part (like the primordial apple tree). */
public class AncientTreePiece extends StructurePiece {
	private final long treeSeed;
	private final BlockPos base;

	public AncientTreePiece(long treeSeed, BlockPos base) {
		super(ModStructureTypes.ANCIENT_TREE_PIECE, 0, box(AncientTreeShape.of(treeSeed), base));
		this.treeSeed = treeSeed;
		this.base = base;
	}

	public AncientTreePiece(CompoundTag tag) {
		super(ModStructureTypes.ANCIENT_TREE_PIECE, tag);
		this.treeSeed = tag.getLongOr("TreeSeed", 0L);
		this.base = new BlockPos(tag.getIntOr("BaseX", 0), tag.getIntOr("BaseY", 0), tag.getIntOr("BaseZ", 0));
	}

	private static BoundingBox box(AncientTreeShape shape, BlockPos base) {
		// a bit lower than the shape, for roots reaching down a slope
		return new BoundingBox(base.getX() + shape.minX(), base.getY() + shape.minY() - 12, base.getZ() + shape.minZ(),
				base.getX() + shape.maxX(), base.getY() + shape.maxY(), base.getZ() + shape.maxZ());
	}

	@Override
	protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
		tag.putLong("TreeSeed", treeSeed);
		tag.putInt("BaseX", base.getX());
		tag.putInt("BaseY", base.getY());
		tag.putInt("BaseZ", base.getZ());
	}

	@Override
	public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
			RandomSource random, BoundingBox chunkBox, ChunkPos chunkPos, BlockPos pivot) {
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		AncientTreeShape.of(treeSeed).forEach((x, y, z, type) -> {
			pos.set(base.getX() + x, base.getY() + y, base.getZ() + z);
			if (chunkBox.isInside(pos)) {
				AncientTreeBlocks.place(level, pos.immutable(), y, type);
			}
		});
	}
}
