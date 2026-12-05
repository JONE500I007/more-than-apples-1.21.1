package net.more.apples.structure.structures.mother_apple_tree;

import java.util.Optional;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.more.apples.structure.custom.ModStructureTypes;

/** The Mother Apple Tree as a structure. Which biomes it appears in is the tag {@code has_structure/mother_apple_tree}. */
public class MotherAppleTreeStructure extends Structure {
	public static final MapCodec<MotherAppleTreeStructure> CODEC = simpleCodec(MotherAppleTreeStructure::new);

	public MotherAppleTreeStructure(StructureSettings settings) {
		super(settings);
	}

	@Override
	protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
		ChunkPos chunk = context.chunkPos();
		WorldgenRandom random = context.random();
		long treeSeed = random.nextLong();
		int x = chunk.getMiddleBlockX(), z = chunk.getMiddleBlockZ();

		LevelHeightAccessor heights = context.heightAccessor();
		int floor = context.chunkGenerator().getFirstOccupiedHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, heights,
				context.randomState());
		int heightLimit = Math.min(heights.getMaxY() - floor - 1, MotherAppleTreeShape.MAX_HEIGHT);
		if (heightLimit < MotherAppleTreeShape.MIN_HEIGHT) {
			return Optional.empty();
		}
		BlockPos base = new BlockPos(x, floor, z);
		return Optional.of(new GenerationStub(base,
				pieces -> pieces.addPiece(new MotherAppleTreePiece(treeSeed, base, heightLimit))));
	}

	@Override
	public StructureType<?> type() {
		return ModStructureTypes.MOTHER_APPLE_TREE;
	}
}
