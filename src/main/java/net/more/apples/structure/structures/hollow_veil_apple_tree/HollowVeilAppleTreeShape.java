package net.more.apples.structure.structures.hollow_veil_apple_tree;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * The shape of one Hollow Veil Apple Tree, relative to the sapling. Everything comes from the seed.
 *
 * <p>A wide hollow trunk woven from strands that spiral both ways, with diamond shaped holes between them; branches
 * only from the top of the trunk, forking into U shaped arms with leaves around them.
 *
 * <p>Plain Java on purpose (no Minecraft classes), so {@code tools/TreePreview.java} can draw it.
 */
public final class HollowVeilAppleTreeShape {
	/** Types 1..23 are leaves, the number being the distance to the nearest wood. */
	public static final byte WOOD = 100;
	private static final int DECAY_DISTANCE = 24;

	/** Width of the trunk, outside. */
	public static final int MIN_TRUNK_WIDTH = 15, MAX_TRUNK_WIDTH = 25;
	/** Height of the woven trunk; branches start at its top. */
	public static final int MIN_TRUNK = 42, TRUNK_SPREAD = 4;
	/** How far the limbs reach out from the trunk before they fork; the arms add about 10 more. */
	private static final int LIMB_OUT = 9;
	/** Thickness of the trunk wall. */
	private static final double WALL = 2.2;
	/** The solid band at the foot. */
	private static final int FOOT = 3;
	/** How much of each arm, from where it starts, has no leaves. */
	private static final double BARE = 0.3;

	private static final Map<Long, HollowVeilAppleTreeShape> CACHE = new LinkedHashMap<>(16, 0.75F, true) {
		@Override
		protected boolean removeEldestEntry(Map.Entry<Long, HollowVeilAppleTreeShape> eldest) {
			return size() > 32;
		}
	};

	private record Pos(int x, int y, int z) {
		Pos[] neighbours() {
			return new Pos[] {new Pos(x + 1, y, z), new Pos(x - 1, y, z), new Pos(x, y + 1, z),
					new Pos(x, y - 1, z), new Pos(x, y, z + 1), new Pos(x, y, z - 1)};
		}
	}

	@FunctionalInterface
	public interface BlockAction {
		void accept(int x, int y, int z, byte type);
	}

	/** Wood first, then leaves from the nearest to the farthest. */
	private final Map<Pos, Byte> blocks = new LinkedHashMap<>();
	private final double radius;
	private final int trunkHeight;
	private int minX, minY, minZ, maxX, maxY, maxZ;

	public static HollowVeilAppleTreeShape of(long seed) {
		synchronized (CACHE) {
			return CACHE.computeIfAbsent(seed, HollowVeilAppleTreeShape::new);
		}
	}

	private HollowVeilAppleTreeShape(long seed) {
		Random random = new Random(seed);
		int width = MIN_TRUNK_WIDTH + random.nextInt(MAX_TRUNK_WIDTH - MIN_TRUNK_WIDTH + 1);
		radius = width / 2.0;
		trunkHeight = MIN_TRUNK + random.nextInt(TRUNK_SPREAD + 1);
		trunk(random);
		Set<Pos> leaves = new LinkedHashSet<>();
		branches(random, leaves);
		dropLooseWood();
		leaves.removeAll(blocks.keySet());
		addLeaves(leaves);
		for (Pos p : blocks.keySet()) {
			minX = Math.min(minX, p.x); minY = Math.min(minY, p.y); minZ = Math.min(minZ, p.z);
			maxX = Math.max(maxX, p.x); maxY = Math.max(maxY, p.y); maxZ = Math.max(maxZ, p.z);
		}
	}

	public void forEach(BlockAction action) {
		blocks.forEach((p, type) -> action.accept(p.x, p.y, p.z, type));
	}

	public int trunkHeight() { return trunkHeight; }
	public double trunkRadius() { return radius; }
	public int minX() { return minX; }
	public int minY() { return minY; }
	public int minZ() { return minZ; }
	public int maxX() { return maxX; }
	public int maxY() { return maxY; }
	public int maxZ() { return maxZ; }

	/** Outer radius of the trunk at a height: flared at the foot, a little narrow in the middle. */
	private double radiusAt(int y) {
		double flare = y < FOOT + 2 ? (FOOT + 2 - y) * 0.35 : 0;
		return radius - 1.0 * Math.sin(Math.PI * y / trunkHeight) + flare;
	}

	private void trunk(Random random) {
		int strands = (int) Math.round(radius * Math.PI * 2 / 10);   // each way: about one every 10 blocks around
		double rise = 11 + random.nextInt(3);                 // height of one hole
		double turn = random.nextDouble(), shift = random.nextDouble();
		double wave = random.nextDouble() * Math.PI * 2;
		int reach = (int) Math.ceil(radius + 4);
		for (int y = 0; y < trunkHeight; y++) {
			double outer = radiusAt(y);
			double wall = y < FOOT ? WALL + 1 : WALL;
			for (int x = -reach; x <= reach; x++) {
				for (int z = -reach; z <= reach; z++) {
					double r = Math.hypot(x, z);
					double angle = Math.atan2(z, x);
					double bumpy = outer + 0.5 * Math.sin(angle * 5 + y * 0.35 + wave);
					if (r > bumpy || r <= bumpy - wall) {
						continue;
					}
					double around = strands * (angle + 0.07 * Math.sin(y * 0.3 + wave)) / (Math.PI * 2);
					boolean strand = near(around + y / rise + turn) < 0.165 || near(around - y / rise + shift) < 0.165;
					if (strand || y < FOOT || y >= trunkHeight - 2) {
						blocks.put(new Pos(x, y, z), WOOD);
					}
				}
			}
		}
	}

	/** The weaving can leave a stray block that touches nothing by a face: only what joins the foot stays. */
	private void dropLooseWood() {
		Set<Pos> joined = new LinkedHashSet<>();
		ArrayDeque<Pos> queue = new ArrayDeque<>();
		for (Pos p : blocks.keySet()) {
			if (p.y == 0) {                                    // the foot is a solid ring
				joined.add(p);
				queue.add(p);
			}
		}
		while (!queue.isEmpty()) {
			for (Pos n : queue.poll().neighbours()) {
				if (blocks.containsKey(n) && joined.add(n)) {
					queue.add(n);
				}
			}
		}
		blocks.keySet().retainAll(joined);
	}

	/** Distance to the nearest whole number. */
	private static double near(double value) {
		return Math.abs(value - Math.rint(value));
	}

	/** Limbs out of the top ring of the trunk, with U shaped arms half way along and a fork of them at the end. */
	private void branches(Random random, Set<Pos> leaves) {
		int limbs = (int) Math.round(radius * Math.PI * 2 / 7) + random.nextInt(2);
		double start = random.nextDouble() * Math.PI * 2;
		for (int i = 0; i < limbs; i++) {
			double angle = start + i * Math.PI * 2 / limbs + (random.nextDouble() - 0.5) * 0.25;
			double r = radiusAt(trunkHeight - 1) - WALL / 2;
			double x = Math.cos(angle) * r, y = trunkHeight - 2, z = Math.sin(angle) * r;
			// every third limb goes up and a little inwards, so the crown is closed on top
			boolean up = i % 3 == 0;
			double out = up ? -2 - random.nextDouble() * 3 : LIMB_OUT + random.nextDouble() * 4;
			double rise = up ? 7 + random.nextDouble() * 3 : 3 + random.nextDouble() * 5;
			double ex = x + Math.cos(angle) * out, ey = y + rise, ez = z + Math.sin(angle) * out;
			branch(x, y, z, ex, ey, ez, true, null);
			if (!up) {                                          // half way: one arm to each side
				for (int side = -1; side <= 1; side += 2) {
					arm(random, leaves, (x + ex) / 2, (y + ey) / 2, (z + ez) / 2, angle + side * (Math.PI / 2),
							4 + random.nextDouble() * 3, 3 + random.nextDouble() * 4);
				}
			}
			// two arms to the sides make the U; a third one goes on outwards
			for (int side = -1; side <= 1; side += 2) {
				arm(random, leaves, ex, ey, ez, angle + side * (Math.PI / 2 + (random.nextDouble() - 0.5) * 0.5),
						5 + random.nextDouble() * 3, 4 + random.nextDouble() * 4);
			}
			arm(random, leaves, ex, ey, ez, up ? angle + Math.PI : angle, 8 + random.nextDouble() * 3,
					4 + random.nextDouble() * 4);
		}
	}

	/** Out sideways, then bending upwards; with leaves around all but its first part. */
	private void arm(Random random, Set<Pos> leaves, double x, double y, double z, double angle, double out, double rise) {
		double ex = x + Math.cos(angle) * out, ez = z + Math.sin(angle) * out;
		List<Pos> trail = new ArrayList<>();
		double px = x, py = y, pz = z;
		for (int i = 1; i <= 6; i++) {
			double t = i / 6.0, a = (1 - t) * (1 - t), b = 2 * t * (1 - t), c = t * t;
			// a curve from the start, towards the corner under the tip, to the tip
			double nx = a * x + (b + c) * ex, ny = (a + b) * y + c * (y + rise), nz = a * z + (b + c) * ez;
			branch(px, py, pz, nx, ny, nz, false, trail);
			px = nx;
			py = ny;
			pz = nz;
		}
		for (int i = (int) (trail.size() * BARE); i < trail.size(); i++) {
			for (Pos leaf : trail.get(i).neighbours()) {
				// the inside of the trunk stays empty
				if (leaf.y >= trunkHeight || Math.hypot(leaf.x, leaf.z) > radiusAt(Math.max(0, leaf.y))) {
					leaves.add(leaf);
				}
			}
		}
	}

	/** A line of wood whose blocks touch with their faces; {@code thick}: 2 by 2. Adds its blocks to {@code trail}. */
	private void branch(double x0, double y0, double z0, double x1, double y1, double z1, boolean thick,
			List<Pos> trail) {
		int steps = (int) Math.ceil(Math.max(Math.abs(x1 - x0), Math.max(Math.abs(y1 - y0), Math.abs(z1 - z0))) * 2) + 1;
		int px = (int) Math.round(x0), py = (int) Math.round(y0), pz = (int) Math.round(z0);
		for (int i = 0; i <= steps; i++) {
			double t = (double) i / steps;
			int x = (int) Math.round(x0 + (x1 - x0) * t), y = (int) Math.round(y0 + (y1 - y0) * t),
					z = (int) Math.round(z0 + (z1 - z0) * t);
			step(px, py, pz, thick, trail);
			while (px != x) { px += Integer.signum(x - px); step(px, py, pz, thick, trail); }
			while (py != y) { py += Integer.signum(y - py); step(px, py, pz, thick, trail); }
			while (pz != z) { pz += Integer.signum(z - pz); step(px, py, pz, thick, trail); }
		}
	}

	private void step(int x, int y, int z, boolean thick, List<Pos> trail) {
		wood(x, y, z, thick);
		if (trail != null) {
			Pos p = new Pos(x, y, z);
			if (trail.isEmpty() || !trail.get(trail.size() - 1).equals(p)) {
				trail.add(p);
			}
		}
	}

	private void wood(int x, int y, int z, boolean thick) {
		int size = thick ? 1 : 0;
		for (int dx = 0; dx <= size; dx++) {
			for (int dz = 0; dz <= size; dz++) {
				blocks.put(new Pos(x + dx, y, z + dz), WOOD);
			}
		}
	}

	/**
	 * Adds the leaves with their distance to the nearest wood, which the game does not work out by itself for
	 * generated blocks. Leaves that don't reach any wood are left out (they would only decay).
	 */
	private void addLeaves(Set<Pos> wanted) {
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
			for (Pos n : p.neighbours()) {
				Integer old = distance.get(n);
				if (old != null && old > next) {
					distance.put(n, next);
					blocks.put(n, (byte) next);
					queue.add(n);
				}
			}
		}
	}
}
