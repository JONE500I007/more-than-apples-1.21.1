package net.more.apples.structure.structures.hollow_veil_apple_tree;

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

/**
 * The Hollow Veil Apple Tree: a hollow woven tree (about 60 blocks tall) placed as a structure.
 *
 * <p>Where it appears comes from the world seed (the structure set's spacing and the biome tag
 * {@code has_structure/hollow_veil_apple_tree}). Its shape comes from a seed made from the world seed too, so
 * <b>the same world seed always gives the same trees in the same places</b>.
 *
 * <p>Only on land or in shallow water, and not too steep: the tree's foot needs ground, not a lake or a cliff.
 */
public class HollowVeilAppleTreeStructure extends Structure {
	public static final MapCodec<HollowVeilAppleTreeStructure> CODEC = simpleCodec(HollowVeilAppleTreeStructure::new);

	/** Highest minus lowest ground around the trunk; steeper than this and no tree is placed. */
	private static final int MAX_SLOPE = 10;

	/** Like mangroves, the tree may stand in water this deep. */
	private static final int MAX_WATER_DEPTH = 4;

	public HollowVeilAppleTreeStructure(StructureSettings settings) {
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
		if (ground - floor > MAX_WATER_DEPTH) {
			return Optional.empty();                       // deep water
		}
		int min = ground, max = ground;
		for (int[] d : new int[][] {{10, 0}, {-10, 0}, {0, 10}, {0, -10}}) {
			int h = generator.getFirstOccupiedHeight(x + d[0], z + d[1], Heightmap.Types.WORLD_SURFACE_WG, heights, randomState);
			min = Math.min(min, h);
			max = Math.max(max, h);
		}
		if (max - min > MAX_SLOPE) {
			return Optional.empty();                       // a cliff or a very steep hill
		}

		BlockPos base = new BlockPos(x, floor, z);
		return Optional.of(new GenerationStub(base, pieces -> pieces.addPiece(new HollowVeilAppleTreePiece(treeSeed, base))));
	}

	@Override
	public StructureType<?> type() {
		return ModStructureTypes.HOLLOW_VEIL_APPLE_TREE;
	}
}
