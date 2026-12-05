package net.more.apples.structure.structures.mother_apple_tree;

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

/** One Mother Apple Tree in the world. Each chunk it reaches places its own part. */
public class MotherAppleTreePiece extends StructurePiece {
	private final long treeSeed;
	private final BlockPos base;
	private final int heightLimit;

	public MotherAppleTreePiece(long treeSeed, BlockPos base, int heightLimit) {
		super(ModStructureTypes.MOTHER_APPLE_TREE_PIECE, 0, box(MotherAppleTreeShape.of(treeSeed, heightLimit), base));
		this.treeSeed = treeSeed;
		this.base = base;
		this.heightLimit = heightLimit;
	}

	public MotherAppleTreePiece(CompoundTag tag) {
		super(ModStructureTypes.MOTHER_APPLE_TREE_PIECE, tag);
		this.treeSeed = tag.getLongOr("TreeSeed", 0L);
		this.base = new BlockPos(tag.getIntOr("BaseX", 0), tag.getIntOr("BaseY", 0), tag.getIntOr("BaseZ", 0));
		this.heightLimit = tag.getIntOr("HeightLimit", MotherAppleTreeShape.MAX_HEIGHT);
	}

	private static BoundingBox box(MotherAppleTreeShape shape, BlockPos base) {
		int reach = MotherAppleTreeShape.MAX_REACH;
		return new BoundingBox(base.getX() - reach, base.getY() + shape.minY(), base.getZ() - reach,
				base.getX() + reach, base.getY() + shape.maxY(), base.getZ() + reach);
	}

	@Override
	protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
		tag.putLong("TreeSeed", treeSeed);
		tag.putInt("BaseX", base.getX());
		tag.putInt("BaseY", base.getY());
		tag.putInt("BaseZ", base.getZ());
		tag.putInt("HeightLimit", heightLimit);
	}

	@Override
	public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
			RandomSource random, BoundingBox chunkBox, ChunkPos chunkPos, BlockPos pivot) {
		MotherAppleTreeBlocks.place(level, base, MotherAppleTreeShape.of(treeSeed, heightLimit),
				chunkBox.minX(), chunkBox.minZ(), chunkBox.maxX(), chunkBox.maxZ(), 2);
	}
}
