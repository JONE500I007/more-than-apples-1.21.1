package net.more.apples.structure.structures.primordial_apple_tree;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.more.apples.block.custom.AncientAppleLeavesBlock;
import net.more.apples.block.wood_type.apple_wood.AppleWoodBlocks;
import net.more.apples.structure.custom.ModStructureTypes;

/**
 * One Primordial Apple Tree in the world: where it stands and its seed (which decides its whole shape).
 *
 * <p>The tree is bigger than a chunk. Minecraft calls {@link #postProcess} once for every chunk the tree's box
 * touches, while that chunk generates, and each call places only the blocks inside that chunk. So the tree is
 * never cut at a chunk border, and nothing has to load the neighbouring chunks.
 */
public class PrimordialAppleTreePiece extends StructurePiece {
	/** Oak wood; the leaves are the tree's own block (oak look) so they can be far from the wood without decaying. */
	static final BlockState WOOD = Blocks.OAK_WOOD.defaultBlockState();
	static final BlockState LEAVES = AppleWoodBlocks.PRIMORDIAL_APPLE_TREE_LEAVES.defaultBlockState();

	static BlockState leaf(PrimordialAppleTreeShape shape, int x, int y, int z) {
		return LEAVES.setValue(AncientAppleLeavesBlock.DISTANCE, shape.leafDistance(x, y, z));
	}

	private final long treeSeed;
	private final BlockPos base;

	public PrimordialAppleTreePiece(long treeSeed, BlockPos base) {
		super(ModStructureTypes.PRIMORDIAL_APPLE_TREE_PIECE, 0, box(PrimordialAppleTreeShape.of(treeSeed), base));
		this.treeSeed = treeSeed;
		this.base = base;
	}

	/** Loaded from the chunk data (the structure is saved with the world). */
	public PrimordialAppleTreePiece(CompoundTag tag) {
		super(ModStructureTypes.PRIMORDIAL_APPLE_TREE_PIECE, tag);
		this.treeSeed = tag.getLongOr("TreeSeed", 0L);
		this.base = new BlockPos(tag.getIntOr("BaseX", 0), tag.getIntOr("BaseY", 0), tag.getIntOr("BaseZ", 0));
	}

	/** The seed that decides this tree's shape (see {@link PrimordialAppleTreeShape#of}). */
	public long treeSeed() {
		return treeSeed;
	}

	/** Where the bottom middle of the trunk stands. */
	public BlockPos base() {
		return base;
	}

	private static BoundingBox box(PrimordialAppleTreeShape shape, BlockPos base) {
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
		PrimordialAppleTreeShape.of(treeSeed).forEach((x, y, z, type) -> {
			pos.set(base.getX() + x, base.getY() + y, base.getZ() + z);
			if (!chunkBox.isInside(pos)) {
				return;                                    // another chunk places this block
			}
			BlockState current = level.getBlockState(pos);
			if (PrimordialAppleTreeShape.isVine(type)) {
				// no canSurvive check: the leaves it hangs on may be in a chunk that isn't placed yet
				if (current.isAir()) {
					level.setBlock(pos, PrimordialAppleTreeReplace.vine(type), 2);
				}
			} else if (type == PrimordialAppleTreeShape.WOOD) {
				// wood goes through the ground (roots, foot) but never through bedrock and the like
				if (!current.is(BlockTags.FEATURES_CANNOT_REPLACE) && !current.getFluidState().is(net.minecraft.tags.FluidTags.LAVA)) {
					PrimordialAppleTreeReplace.set(level, pos, current, WOOD);
				}
			} else if (PrimordialAppleTreeReplace.isSoft(current)) {
				PrimordialAppleTreeReplace.set(level, pos, current, leaf(PrimordialAppleTreeShape.of(treeSeed), x, y, z));
			}
		});
	}
}
