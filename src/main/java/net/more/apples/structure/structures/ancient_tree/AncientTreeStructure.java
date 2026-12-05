package net.more.apples.structure.structures.ancient_tree;

import java.util.Optional;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.more.apples.structure.custom.ModStructureTypes;

/** The Ancient Apple Tree as a structure. Only on dry land that is not too steep. */
public class AncientTreeStructure extends Structure {
	public static final MapCodec<AncientTreeStructure> CODEC = simpleCodec(AncientTreeStructure::new);

	/** Highest minus lowest ground around the trunk; steeper than this and no tree is placed. */
	private static final int MAX_SLOPE = 10;

	public AncientTreeStructure(StructureSettings settings) {
		super(settings);
	}

	@Override
	protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
		ChunkPos chunk = context.chunkPos();
		WorldgenRandom random = context.random();        // already seeded from the world seed and this chunk
		int x = chunk.getMinBlockX() + 4 + random.nextInt(8);
		int z = chunk.getMinBlockZ() + 4 + random.nextInt(8);
		long treeSeed = random.nextLong();

		ChunkGenerator generator = context.chunkGenerator();
		LevelHeightAccessor heights = context.heightAccessor();
		RandomState randomState = context.randomState();
		int ground = generator.getFirstOccupiedHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, heights, randomState);
		int floor = generator.getFirstOccupiedHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, heights, randomState);
		if (floor < ground || ground <= generator.getSeaLevel()) {
			return Optional.empty();                       // water here
		}
		int min = ground, max = ground;
		for (int[] d : new int[][] {{9, 0}, {-9, 0}, {0, 9}, {0, -9}}) {
			int h = generator.getFirstOccupiedHeight(x + d[0], z + d[1], Heightmap.Types.WORLD_SURFACE_WG, heights, randomState);
			min = Math.min(min, h);
			max = Math.max(max, h);
		}
		if (max - min > MAX_SLOPE) {
			return Optional.empty();                       // a cliff or a very steep hill
		}

		BlockPos base = new BlockPos(x, ground + 1, z);   // the block above the ground, where a sapling would be
		return Optional.of(new GenerationStub(base, pieces -> pieces.addPiece(new AncientTreePiece(treeSeed, base))));
	}

	@Override
	public StructureType<?> type() {
		return ModStructureTypes.ANCIENT_TREE;
	}
}
