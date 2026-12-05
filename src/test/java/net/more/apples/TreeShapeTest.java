package net.more.apples;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.more.apples.structure.structures.ancient_tree.AncientTreeShape;
import net.minecraft.core.BlockPos;
import net.more.apples.structure.growth.GrowingTree;
import net.more.apples.structure.structures.mother_apple_tree.MotherAppleTreeGrowing;
import net.more.apples.structure.structures.mother_apple_tree.MotherAppleTreeShape;
import net.more.apples.structure.structures.primordial_apple_tree.PrimordialAppleTreeShape;
import org.junit.jupiter.api.Test;

/** Tree shapes: rules that must hold, and how long the shape work takes (printed, see "PERF" lines). */
class TreeShapeTest {
	/** Blocks above a planting spot on ordinary ground (y 64) under the raised ceiling (y 511). */
	private static final int ROOM = 511 - 64 - 1;
	private static final int REACH = MotherAppleTreeShape.MAX_REACH;

	private static String key(int x, int y, int z) {
		return x + "," + y + "," + z;
	}

	private static Map<String, Byte> area(MotherAppleTreeShape tree, int x0, int z0, int x1, int z1) {
		Map<String, Byte> blocks = new HashMap<>();
		tree.forEachIn(x0, z0, x1, z1, (x, y, z, type) ->
				assertEquals(null, blocks.put(key(x, y, z), type), "same block given twice"));
		return blocks;
	}

	@Test
	void motherSameSeedSameTree() {
		Map<String, Byte> first = area(MotherAppleTreeShape.of(11, ROOM), -48, -48, 47, 47);
		for (long other = 100; other < 110; other++) {
			MotherAppleTreeShape.of(other, ROOM);                     // push seed 11 out of the cache
		}
		assertEquals(first, area(MotherAppleTreeShape.of(11, ROOM), -48, -48, 47, 47));
		assertNotEquals(first, area(MotherAppleTreeShape.of(12, ROOM), -48, -48, 47, 47));
	}

	@Test
	void motherPiecesMakeTheSameTreeAsOneBigArea() {
		MotherAppleTreeShape tree = MotherAppleTreeShape.of(5, ROOM);
		Map<String, Byte> pieces = new HashMap<>();
		for (int x = 24; x < 56; x += 8) {
			for (int z = -16; z < 16; z += 8) {
				pieces.putAll(area(tree, x, z, x + 7, z + 7));
			}
		}
		assertEquals(area(tree, 24, -16, 55, 15), pieces);
	}

	/** The tree grows layer by layer from the bottom: the layers together must be the whole area. */
	@Test
	void motherLayersMakeTheSameTree() {
		MotherAppleTreeShape tree = MotherAppleTreeShape.of(5, ROOM);
		for (int[] corner : new int[][] {{-8, -8}, {24, -16}, {96, 40}}) {
			Map<String, Byte> layers = new HashMap<>();
			for (int y = -160; y <= MotherAppleTreeShape.MAX_HEIGHT; y += 8) {
				tree.forEachIn(corner[0], corner[1], corner[0] + 15, corner[1] + 15, y, y + 7,
						(x, by, z, type) -> assertEquals(null, layers.put(key(x, by, z), type), "same block given twice"));
			}
			assertEquals(area(tree, corner[0], corner[1], corner[0] + 15, corner[1] + 15), layers);
		}
		assertTrue(tree.minY() > -160, "a root below the lowest layer: " + tree.minY());
	}

	@Test
	void motherStaysInsideItsLimits() {
		for (long seed = 1; seed <= 20; seed++) {
			MotherAppleTreeShape tree = MotherAppleTreeShape.of(seed, ROOM);
			assertTrue(tree.height() >= 340 && tree.height() <= MotherAppleTreeShape.MAX_HEIGHT, "height " + tree.height());
			assertTrue(tree.trunkWidth() >= 55 && tree.trunkWidth() <= 85, "trunk " + tree.trunkWidth());
			assertTrue(tree.maxY() <= ROOM, "top " + tree.maxY());
			// from ground at y 64 the very tips may reach the bedrock layer (they are just left out there)
			assertTrue(tree.minY() >= -150, "roots far too deep: " + tree.minY());
		}
	}

	@Test
	void motherShrinksUnderALowCeiling() {
		MotherAppleTreeShape tree = MotherAppleTreeShape.of(3, MotherAppleTreeShape.MIN_HEIGHT);
		assertEquals(MotherAppleTreeShape.MIN_HEIGHT, tree.height());
		assertTrue(tree.maxY() <= MotherAppleTreeShape.MIN_HEIGHT);
	}

	@Test
	void motherSideRootsGoAsDeepAsTheMiddle() {
		for (long seed = 1; seed <= 5; seed++) {
			int[] deepest = {0, 0};                              // middle, sides
			MotherAppleTreeShape.of(seed, ROOM).forEachIn(-REACH, -REACH, REACH, REACH, (x, y, z, type) -> {
				int i = Math.hypot(x, z) < 40 ? 0 : Math.hypot(x, z) > 70 ? 1 : -1;
				if (i >= 0) {
					deepest[i] = Math.min(deepest[i], y);
				}
			});
			System.out.println("PERF roots seed " + seed + ": deepest under the middle " + -deepest[0] + ", at the sides " + -deepest[1]);
			assertTrue(deepest[1] <= deepest[0] * 0.8, "middle " + deepest[0] + " sides " + deepest[1]);
		}
	}

	/** With the tree whole, no leaf may be too far from wood (it would decay as soon as something touched it). */
	@Test
	void motherLeavesAreCloseEnoughToWood() {
		MotherAppleTreeShape tree = MotherAppleTreeShape.of(15, ROOM);
		int side = 2 * REACH + 1, from = (int) (tree.height() * 0.55), tall = tree.maxY() - from + 1;
		byte[] block = new byte[side * side * tall];           // 1 leaf not reached yet, 2 wood or reached
		int[] queue = new int[block.length / 4];
		int[] end = {0};
		long[] leaves = {0};
		tree.forEachIn(-REACH, -REACH, REACH, REACH, (x, y, z, type) -> {
			if (y < from) {
				return;
			}
			int i = ((x + REACH) * side + (z + REACH)) * tall + (y - from);
			if (type == MotherAppleTreeShape.WOOD) {
				block[i] = 2;
				queue[end[0]++] = i;
			} else {
				block[i] = 1;
				leaves[0]++;
			}
		});
		int[] step = {1, -1, tall, -tall, tall * side, -tall * side};
		int read = 0;
		long reached = 0;
		for (int distance = 1; distance <= MotherAppleTreeShape.MAX_DISTANCE; distance++) {
			for (int stop = end[0]; read < stop; read++) {
				for (int s : step) {
					int n = queue[read] + s;
					if (n >= 0 && n < block.length && block[n] == 1) {
						block[n] = 2;
						reached++;
						if (end[0] == queue.length) {
							System.arraycopy(queue, read, queue, 0, end[0] - read);
							end[0] -= read;
							stop -= read;
							read = 0;
						}
						queue[end[0]++] = n;
					}
				}
			}
		}
		double cut = 100.0 * (leaves[0] - reached) / leaves[0];
		System.out.printf("PERF mother leaves: %d, too far from wood: %.3f%%%n", leaves[0], cut);
		assertTrue(cut < 0.5, "leaves that would decay on a whole tree: " + cut + "%");
	}

	/**
	 * Each leaf must say exactly "one more than my nearest neighbour". If not, cutting wood is not passed on and the
	 * leaves never decay.
	 */
	@Test
	void motherLeafDistancesAgreeWithTheNeighbours() {
		MotherAppleTreeShape tree = MotherAppleTreeShape.of(15, ROOM);
		Map<String, Byte> blocks = area(tree, 66, -24, 113, 23);
		long[] checked = {0, 0};
		blocks.forEach((position, type) -> {
			if (type == MotherAppleTreeShape.WOOD || type == MotherAppleTreeShape.MAX_DISTANCE) {
				return;
			}
			String[] p = position.split(",");
			int x = Integer.parseInt(p[0]), y = Integer.parseInt(p[1]), z = Integer.parseInt(p[2]);
			if (x <= 66 || x >= 113 || z <= -24 || z >= 23) {
				return;                                          // a neighbour is outside the piece
			}
			int nearest = 1000;
			for (int[] s : new int[][] {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}}) {
				Byte n = blocks.get(key(x + s[0], y + s[1], z + s[2]));
				if (n != null) {
					nearest = Math.min(nearest, n == MotherAppleTreeShape.WOOD ? 0 : n);
				}
			}
			checked[0]++;
			if (type != nearest + 1) {
				checked[1]++;
			}
		});
		assertTrue(checked[0] > 10_000, "too few leaves in the piece: " + checked[0]);
		assertEquals(0, checked[1], "leaves that disagree, of " + checked[0]);
	}

	/** After a world is opened again the shape is built anew: every part must be what it was, block for block. */
	@Test
	void motherPartsAreTheSameAfterBuildingTheShapeAgain() {
		MotherAppleTreeGrowing growing = new MotherAppleTreeGrowing();
		BlockPos base = new BlockPos(1003, 64, -517);
		java.util.List<Integer> indices = new java.util.ArrayList<>();
		for (int i = 0; i < growing.parts() && indices.size() < 60; i += 997) {
			if (growing.hasBlocks(21, base, ROOM, i, -64, 511)) {
				indices.add(i);
			}
		}
		assertTrue(indices.stream().anyMatch(i -> i < growing.parts() / 2), "no wood part");
		assertTrue(indices.stream().anyMatch(i -> i >= growing.parts() / 2), "no leaf part");
		java.util.List<GrowingTree.Part> before = indices.stream().map(i -> growing.part(21, base, ROOM, i)).toList();
		growing.finished(21, ROOM);
		for (long other = 100; other < 110; other++) {
			MotherAppleTreeShape.of(other, ROOM);
		}
		for (int k = 0; k < indices.size(); k++) {
			GrowingTree.Part now = growing.part(21, base, ROOM, indices.get(k));
			org.junit.jupiter.api.Assertions.assertArrayEquals(before.get(k).x(), now.x());
			org.junit.jupiter.api.Assertions.assertArrayEquals(before.get(k).y(), now.y());
			org.junit.jupiter.api.Assertions.assertArrayEquals(before.get(k).type(), now.type());
		}
	}

	/** Parts said to be empty are skipped: none of them may have a block. */
	@Test
	void motherSkippedPartsAreReallyEmpty() {
		MotherAppleTreeGrowing growing = new MotherAppleTreeGrowing();
		BlockPos base = new BlockPos(5, 64, 9);
		int empty = 0, checked = 0;
		for (int i = 0; i < growing.parts(); i++) {
			if (!growing.hasBlocks(15, base, ROOM, i, -200, 600)) {
				if (empty++ % 251 == 0) {
					assertEquals(0, growing.part(15, base, ROOM, i).size(), "skipped part " + i + " has blocks");
					checked++;
				}
			}
		}
		System.out.printf("PERF mother parts: %d in all, %d empty and skipped (%d checked)%n", growing.parts(), empty, checked);
	}

	@Test
	void motherCost() {
		long start = System.nanoTime();
		MotherAppleTreeShape tree = MotherAppleTreeShape.of(777, ROOM);
		double build = (System.nanoTime() - start) / 1e6;
		long[] total = {0};
		double worst = 0, sum = 0;
		for (int x = -REACH - 8; x <= REACH; x += 8) {
			for (int z = -REACH - 8; z <= REACH; z += 8) {
				long from = System.nanoTime();
				tree.forEachIn(x, z, x + 7, z + 7, (a, b, c, type) -> total[0]++);
				double ms = (System.nanoTime() - from) / 1e6;
				worst = Math.max(worst, ms);
				sum += ms;
			}
		}
		System.out.printf("PERF mother: build %.1f ms, %d blocks, shape work %.0f ms in all, worst 8x8 piece %.1f ms%n",
				build, total[0], sum, worst);
		// loose limits only: a slow computer must not fail the build, read the PERF lines for the real numbers
		assertTrue(sum < 300_000, "shape work far too slow");
		assertTrue(total[0] < 12_000_000, "tree has grown past 12 million blocks");
	}

	/** World generation walks the whole shape once for every chunk the tree touches: this is that cost. */
	@Test
	void primordialAndAncientCostPerChunk() {
		for (int seed = 1; seed <= 20; seed++) {
			PrimordialAppleTreeShape.of(seed).forEach((x, y, z, type) -> { });       // warm up
			AncientTreeShape.of(seed).forEach((x, y, z, type) -> { });
		}
		long[] count = {0, 0};
		PrimordialAppleTreeShape primordial = PrimordialAppleTreeShape.of(7);
		AncientTreeShape ancient = AncientTreeShape.of(7);
		long a = System.nanoTime();
		for (int i = 0; i < 20; i++) {
			primordial.forEach((x, y, z, type) -> count[0]++);
		}
		long b = System.nanoTime();
		for (int i = 0; i < 20; i++) {
			ancient.forEach((x, y, z, type) -> count[1]++);
		}
		long c = System.nanoTime();
		System.out.printf("PERF primordial: %d blocks, %.1f ms per chunk%n", count[0] / 20, (b - a) / 20e6);
		System.out.printf("PERF ancient: %d blocks, %.1f ms per chunk%n", count[1] / 20, (c - b) / 20e6);
		assertTrue((b - a) / 20e6 < 1000 && (c - b) / 20e6 < 1000, "walking a shape is too slow for world generation");
	}

	@Test
	void ceilingIsRaisedForOverworldAndEnd() throws Exception {
		for (String name : new String[] {"overworld", "the_end"}) {
			String json = Files.readString(Path.of("src/main/resources/data/minecraft/dimension_type/" + name + ".json"));
			assertEquals(511, number(json, "min_y") + number(json, "height") - 1, name);
		}
	}

	private static int number(String json, String key) {
		Matcher m = Pattern.compile("\"" + key + "\": *(-?[0-9]+)").matcher(json);
		assertTrue(m.find(), key);
		return Integer.parseInt(m.group(1));
	}
}
