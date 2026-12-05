package net.more.apples;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.more.apples.structure.structures.hollow_veil_apple_tree.HollowVeilAppleTreeShape;
import org.junit.jupiter.api.Test;

class HollowVeilShapeTest {
	private record Pos(int x, int y, int z) {
	}

	private static final int[][] FACES = {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};

	private static Map<Pos, Byte> blocks(HollowVeilAppleTreeShape shape) {
		Map<Pos, Byte> blocks = new HashMap<>();
		shape.forEach((x, y, z, type) -> blocks.put(new Pos(x, y, z), type));
		return blocks;
	}

	@Test
	void trunkIsHollowWithHolesAndHasTheAskedWidth() {
		for (long seed = 0; seed < 30; seed++) {
			HollowVeilAppleTreeShape shape = HollowVeilAppleTreeShape.of(seed);
			Map<Pos, Byte> blocks = blocks(shape);
			double width = shape.trunkRadius() * 2;
			assertTrue(width >= 15 && width <= 25, "width " + width);
			int wall = 0, hole = 0;
			for (int y = 5; y < shape.trunkHeight() - 3; y++) {
				for (int x = -2; x <= 2; x++) {
					for (int z = -2; z <= 2; z++) {
						assertFalse(blocks.containsKey(new Pos(x, y, z)), "something inside the trunk, seed " + seed);
					}
				}
				for (int degree = 0; degree < 360; degree += 3) {
					boolean found = false;
					for (double r = shape.trunkRadius() - 6; r <= shape.trunkRadius() + 2; r += 0.5) {
						found |= blocks.containsKey(new Pos((int) Math.round(Math.cos(Math.toRadians(degree)) * r), y,
								(int) Math.round(Math.sin(Math.toRadians(degree)) * r)));
					}
					if (found) {
						wall++;
					} else {
						hole++;
					}
				}
			}
			assertTrue(hole > (wall + hole) / 10 && wall > hole, "wall " + wall + " holes " + hole + ", seed " + seed);
		}
	}

	@Test
	void woodIsOnePieceAndLeavesKnowTheirDistance() {
		for (long seed = 0; seed < 30; seed++) {
			Map<Pos, Byte> blocks = blocks(HollowVeilAppleTreeShape.of(seed));
			List<Pos> queue = new ArrayList<>();
			Map<Pos, Integer> seen = new HashMap<>();
			queue.add(blocks.keySet().stream().filter(p -> p.y == 0 && blocks.get(p) == HollowVeilAppleTreeShape.WOOD)
					.findFirst().orElseThrow());
			seen.put(queue.get(0), 0);
			for (int i = 0; i < queue.size(); i++) {
				Pos p = queue.get(i);
				for (int[] f : FACES) {
					Pos n = new Pos(p.x + f[0], p.y + f[1], p.z + f[2]);
					if (blocks.getOrDefault(n, (byte) 0) == HollowVeilAppleTreeShape.WOOD && seen.putIfAbsent(n, 0) == null) {
						queue.add(n);
					}
				}
			}
			assertEquals(blocks.values().stream().filter(t -> t == HollowVeilAppleTreeShape.WOOD).count(), queue.size(),
					"loose wood, seed " + seed);
			blocks.forEach((p, type) -> {
				if (type == HollowVeilAppleTreeShape.WOOD) {
					return;
				}
				int nearest = 24;
				for (int[] f : FACES) {
					Byte n = blocks.get(new Pos(p.x + f[0], p.y + f[1], p.z + f[2]));
					if (n != null) {
						nearest = Math.min(nearest, n == HollowVeilAppleTreeShape.WOOD ? 1 : n + 1);
					}
				}
				assertEquals(nearest, (int) type, "leaf distance at " + p);
				assertTrue(type >= 1 && type <= 23);
			});
		}
	}

	@Test
	void theSameSeedGivesTheSameTreeAndSeedsDiffer() {
		Map<Pos, Byte> first = blocks(HollowVeilAppleTreeShape.of(100));
		for (long seed = 101; seed < 140; seed++) {
			HollowVeilAppleTreeShape.of(seed);                 // push the first one out of the cache
		}
		assertEquals(first, blocks(HollowVeilAppleTreeShape.of(100)));
		assertFalse(first.equals(blocks(HollowVeilAppleTreeShape.of(101))));
	}
}
