package net.more.apples.structure.structures.ancient_tree;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * The shape of one Ancient Apple Tree, relative to the block the sapling stood on. Everything comes from the seed.
 *
 * <p>Ported from the old AncientAppleTreePlan. That one looked at the world while planning; this one assumes flat
 * ground (everything from y = 0 up is air), so the same seed always gives the same tree.
 *
 * <p>Plain Java on purpose (no Minecraft classes), so {@code tools/TreePreview.java} can draw it.
 */
public final class AncientTreeShape {
	/** Types 1..23 are leaves, the number being the distance to the nearest log. */
	public static final byte LOG_X = 100, LOG_Y = 101, LOG_Z = 102;
	private static final int DECAY_DISTANCE = 24;

	private static final double TRUNK_HEIGHT_SCALE = 0.618;
	private static final double BRANCH_SLOPE = 0.381;
	private static final double BRANCH_LENGTH_MAGIC = 0.328;

	/** North, east, south, west: +1 is clockwise. */
	private static final int[] DX = {0, 1, 0, -1}, DZ = {-1, 0, 1, 0};

	private static final Map<Long, AncientTreeShape> CACHE = new LinkedHashMap<>(16, 0.75F, true) {
		@Override
		protected boolean removeEldestEntry(Map.Entry<Long, AncientTreeShape> eldest) {
			return size() > 32;
		}
	};

	private record Pos(int x, int y, int z) {
		Pos move(int dir) {
			return new Pos(x + DX[dir], y, z + DZ[dir]);
		}
	}

	/** In placing order: logs first, then leaves from the nearest to the farthest. */
	private final Map<Pos, Byte> blocks = new LinkedHashMap<>();
	private int minX, minY, minZ, maxX, maxY, maxZ;

	public static AncientTreeShape of(long seed) {
		synchronized (CACHE) {
			return CACHE.computeIfAbsent(seed, AncientTreeShape::new);
		}
	}

	private AncientTreeShape(long seed) {
		build(new Random(seed));
		for (Pos p : blocks.keySet()) {
			minX = Math.min(minX, p.x); minY = Math.min(minY, p.y); minZ = Math.min(minZ, p.z);
			maxX = Math.max(maxX, p.x); maxY = Math.max(maxY, p.y); maxZ = Math.max(maxZ, p.z);
		}
	}

	public static boolean isLog(byte type) {
		return type >= LOG_X;
	}

	@FunctionalInterface
	public interface BlockAction {
		void accept(int x, int y, int z, byte type);
	}

	public void forEach(BlockAction action) {
		blocks.forEach((p, type) -> action.accept(p.x, p.y, p.z, type));
	}

	public int minX() { return minX; }
	public int minY() { return minY; }
	public int minZ() { return minZ; }
	public int maxX() { return maxX; }
	public int maxY() { return maxY; }
	public int maxZ() { return maxZ; }

	private void build(Random random) {
		int height = 30 + random.nextInt(9) + random.nextInt(8);
		int trunkHeight = (int) Math.floor(height * TRUNK_HEIGHT_SCALE);

		// trunk: thick at the bottom, thin at the top
		for (int y = 0; y < trunkHeight; y++) {
			int size = y < trunkHeight / 3 ? 2 : y < trunkHeight * 2 / 3 ? 1 : 0;
			for (int ox = -size; ox <= size; ox++) {
				for (int oz = -size; oz <= size; oz++) {
					if (Math.abs(ox) <= 1 || Math.abs(oz) <= 1) {
						log(new Pos(ox, y, oz), LOG_Y);
					}
				}
			}
		}

		roots(random);

		// branches
		int crown = height + 2;
		int clustersPerY = Math.min(3, (int) Math.floor(1.382 + Math.pow(crown / 13.0, 2.0)));
		List<Pos> foliage = new ArrayList<>();
		foliage.add(new Pos(0, crown - 5, 0));
		for (int y = crown - 5; y >= 0; y--) {
			float shape = treeShape(crown, y);
			if (shape < 0.0F) {
				continue;
			}
			for (int i = 0; i < clustersPerY; i++) {
				double radius = 1.7 * shape * (random.nextFloat() + BRANCH_LENGTH_MAGIC);
				double angle = random.nextFloat() * 2.0F * Math.PI;
				Pos end = new Pos((int) Math.floor(radius * Math.sin(angle) + 0.5), y - 1,
						(int) Math.floor(radius * Math.cos(angle) + 0.5));
				double branchHeight = end.y - Math.sqrt(end.x * end.x + end.z * end.z) * BRANCH_SLOPE;
				int base = branchHeight > trunkHeight ? trunkHeight : (int) branchHeight;
				if (base >= height * 0.2) {
					line(new Pos(0, base, 0), end);
					foliage.add(end);
				}
			}
		}

		line(new Pos(0, 0, 0), new Pos(0, trunkHeight, 0));

		List<Pos> leaves = new ArrayList<>();
		for (Pos center : foliage) {
			foliage(center, leaves);
		}
		addLeaves(leaves);
	}

	private void roots(Random random) {
		int startHeight = 3;
		for (int dir = 0; dir < 4; dir++) {
			int count = between(random, 2, 3);
			for (int r = 0; r < count; r++) {
				int length = between(random, 25, 40);
				int side = (dir + 1) % 4;
				Pos pos = new Pos(DX[side] * (r - 1), startHeight, DZ[side] * (r - 1));
				int current = dir;

				for (int i = 1; i <= length; i++) {
					float chance = random.nextFloat();
					if (i > 1) {
						if (chance < 0.4f) current = (current + 1) % 4;
						else if (chance < 0.7f) current = (current + 3) % 4;
					}
					pos = pos.move(current);
					float progress = (float) i / length;
					pos = new Pos(pos.x, Math.round(startHeight * (1.0f - progress)), pos.z);
					byte axis = axis(current);
					int thickness = Math.max(1, Math.round(startHeight * (1.0f - progress)));

					for (int h = 0; h < thickness; h++) {
						log(new Pos(pos.x, h, pos.z), axis);
					}
					if (pos.y - 1 >= 0) {
						dropRoots(pos, random);
					}

					if (thickness == 1 && i == length) {      // a thin tail at the end
						int tail = between(random, 4, 8);
						int tailDir = current;
						for (int t = 1; t <= tail; t++) {
							if (random.nextFloat() < 0.3f) {
								tailDir = (tailDir + (random.nextBoolean() ? 1 : 3)) % 4;
							}
							pos = pos.move(tailDir);
							Pos ground = new Pos(pos.x, 0, pos.z);
							log(ground, axis(tailDir));
							dropRoots(ground, random);
						}
					}

					if (i < length / 2 && random.nextFloat() < 0.5f) {
						Pos wide = pos.move((current + 1) % 4);
						log(wide, axis);
						dropRoots(wide, random);
					}
				}
			}
		}
	}

	/** A root hanging down to the ground, with small offshoots, spreading where it lands. */
	private void dropRoots(Pos start, Random random) {
		int depth = between(random, 7, 15);
		Pos ground = null;
		int branch = random.nextInt(4);

		for (int d = 1; d <= depth && start.y - d >= 0; d++) {
			Pos drop = new Pos(start.x, start.y - d, start.z);
			log(drop, LOG_Y);
			ground = drop;
			if (random.nextFloat() < 0.2f) {
				if (random.nextFloat() < 0.4f) branch = (branch + 1) % 4;
				else if (random.nextFloat() < 0.7f) branch = (branch + 3) % 4;
				int length = between(random, 2, 5);
				Pos pos = drop;
				for (int b = 0; b < length; b++) {
					if (random.nextFloat() < 0.3f) {
						branch = (branch + (random.nextBoolean() ? 1 : 3)) % 4;
					}
					pos = pos.move(branch);
					log(pos, axis(branch));
				}
			}
		}

		if (ground != null && ground.y == 0) {
			int length = between(random, 4, 8);
			int spread = random.nextInt(4);
			Pos pos = ground;
			for (int s = 1; s <= length; s++) {
				float r = random.nextFloat();
				if (r < 0.4f) spread = (spread + 1) % 4;
				else if (r < 0.7f) spread = (spread + 3) % 4;
				pos = pos.move(spread);
				log(pos, axis(spread));
				if (random.nextFloat() < 0.3f) {
					log(pos.move((spread + 1) % 4), axis(spread));
				}
			}
		}
	}

	private static void foliage(Pos center, List<Pos> leaves) {
		int leafRadius = 4, foliageHeight = 6, offset = 4;
		for (int yo = offset; yo >= offset - foliageHeight; yo--) {
			float progress = (float) (offset - yo) / foliageHeight;
			int radius = Math.round(leafRadius * (float) Math.sin(Math.PI * progress) + leafRadius * 0.5f);
			for (int dx = -radius; dx <= radius; dx++) {
				for (int dz = -radius; dz <= radius; dz++) {
					if ((dx + 0.5F) * (dx + 0.5F) + (dz + 0.5F) * (dz + 0.5F) <= radius * radius) {
						leaves.add(new Pos(center.x + dx, center.y + yo, center.z + dz));
					}
				}
			}
		}
	}

	/**
	 * Adds the leaves with their distance to the nearest log, which the game does not work out by itself for
	 * generated blocks. Leaves too far from any log are left out (they would only decay).
	 */
	private void addLeaves(List<Pos> wanted) {
		Map<Pos, Integer> distance = new HashMap<>();
		for (Pos p : wanted) {
			if (!blocks.containsKey(p)) {
				distance.put(p, DECAY_DISTANCE);
			}
		}
		ArrayDeque<Pos> queue = new ArrayDeque<>(blocks.keySet());
		while (!queue.isEmpty()) {
			Pos p = queue.poll();
			int next = distance.getOrDefault(p, 0) + 1;
			if (next >= DECAY_DISTANCE) {
				continue;
			}
			for (Pos n : new Pos[] {new Pos(p.x + 1, p.y, p.z), new Pos(p.x - 1, p.y, p.z), new Pos(p.x, p.y + 1, p.z),
					new Pos(p.x, p.y - 1, p.z), new Pos(p.x, p.y, p.z + 1), new Pos(p.x, p.y, p.z - 1)}) {
				Integer old = distance.get(n);
				if (old != null && old > next) {
					distance.put(n, next);
					blocks.put(n, (byte) next);        // breadth first, so nearer leaves are added earlier
					queue.add(n);
				}
			}
		}
	}

	/** A branch, two blocks thick. */
	private void line(Pos start, Pos end) {
		int dx = end.x - start.x, dy = end.y - start.y, dz = end.z - start.z;
		int steps = Math.max(Math.max(Math.abs(dx), Math.abs(dy)), Math.abs(dz));
		for (int i = 0; i <= steps && steps > 0; i++) {
			Pos p = new Pos(start.x + (int) Math.floor(0.5F + i * ((float) dx / steps)),
					start.y + (int) Math.floor(0.5F + i * ((float) dy / steps)),
					start.z + (int) Math.floor(0.5F + i * ((float) dz / steps)));
			int xd = Math.abs(p.x - start.x), zd = Math.abs(p.z - start.z), max = Math.max(xd, zd);
			byte axis = max == 0 ? LOG_Y : xd == max ? LOG_X : LOG_Z;
			log(p, axis);
			log(axis == LOG_X ? new Pos(p.x, p.y, p.z + 1) : new Pos(p.x + 1, p.y, p.z), axis);
		}
	}

	/** The first log at a position wins. */
	private void log(Pos pos, byte type) {
		blocks.putIfAbsent(pos, type);
	}

	private static byte axis(int dir) {
		return dir % 2 == 0 ? LOG_Z : LOG_X;
	}

	private static int between(Random random, int min, int max) {
		return min + random.nextInt(max - min + 1);
	}

	private static float treeShape(int height, int y) {
		if (y < height * 0.3F) return -1.0F;
		float radius = height / 2.0F;
		float adjacent = radius - y;
		float distance = (float) Math.sqrt(radius * radius - adjacent * adjacent);
		if (adjacent == 0.0F) distance = radius;
		else if (Math.abs(adjacent) >= radius) return 0.0F;
		return distance * 0.5F;
	}
}
