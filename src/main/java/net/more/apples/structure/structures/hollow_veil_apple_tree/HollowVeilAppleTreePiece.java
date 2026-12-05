package net.more.apples.structure.structures.hollow_veil_apple_tree;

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

/**
 * One Hollow Veil Apple Tree in the world: where it stands and its seed (which decides its whole shape).
 *
 * <p>The tree is bigger than a chunk. Minecraft calls {@link #postProcess} once for every chunk the tree's box
 * touches, while that chunk generates, and each call places only the blocks inside that chunk. So the tree is
 * never cut at a chunk border, and nothing has to load the neighbouring chunks.
 */
public class HollowVeilAppleTreePiece extends StructurePiece {
	private final long treeSeed;
	private final BlockPos base;

	public HollowVeilAppleTreePiece(long treeSeed, BlockPos base) {
		super(ModStructureTypes.HOLLOW_VEIL_APPLE_TREE_PIECE, 0, box(HollowVeilAppleTreeShape.of(treeSeed), base));
		this.treeSeed = treeSeed;
		this.base = base;
	}

	/** Loaded from the chunk data (the structure is saved with the world). */
	public HollowVeilAppleTreePiece(CompoundTag tag) {
		super(ModStructureTypes.HOLLOW_VEIL_APPLE_TREE_PIECE, tag);
		this.treeSeed = tag.getLongOr("TreeSeed", 0L);
		this.base = new BlockPos(tag.getIntOr("BaseX", 0), tag.getIntOr("BaseY", 0), tag.getIntOr("BaseZ", 0));
	}

	/** The seed that decides this tree's shape (see {@link HollowVeilAppleTreeShape#of}). */
	public long treeSeed() {
		return treeSeed;
	}

	/** Where the bottom middle of the trunk stands. */
	public BlockPos base() {
		return base;
	}

	private static BoundingBox box(HollowVeilAppleTreeShape shape, BlockPos base) {
		return new BoundingBox(base.getX() + shape.minX(), base.getY() + shape.minY(), base.getZ() + shape.minZ(),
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
		HollowVeilAppleTreeShape.of(treeSeed).forEach((x, y, z, type) -> {
			pos.set(base.getX() + x, base.getY() + y, base.getZ() + z);
			if (chunkBox.isInside(pos)) {                  // other chunks place their own blocks
				HollowVeilAppleTreeBlocks.place(level, pos, y, type);
			}
		});
	}
}
