package net.more.apples.world.mother_tree;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;

/**
 * The shape of one Mother of Apple Trees (a giant tree): which blocks are wood and which are leaves, relative to the tree's base.
 *
 * <p>Everything comes from one number (the tree's seed), so the same seed always gives exactly the same tree.
 * The structure stores that seed, and every chunk the tree reaches asks for the shape again and places only its
 * own part (see {@link MotherTreePiece}).
 *
 * <p>The tree, from the bottom up:
 * <ul>
 *   <li><b>Roots</b>: 6-9 thick roots that spread out over the ground and dive into it (32-40 blocks across).</li>
 *   <li><b>Trunk</b>: thick at the bottom with a flared foot, thinner at the top, leaning and twisting a little.</li>
 *   <li><b>Limbs</b>: 6-8 big limbs from 42% of the height up, nearly flat, each with two side branches.</li>
 *   <li><b>Canopy</b>: flat, wide leaf "pads" at the end of every branch, layers of leaves around the trunk and a
 *       big pad on top (32-44 across).</li>
 * </ul>
 * The whole tree is 70-95 blocks tall.
 *
 * <p>Plain Java on purpose (no Minecraft classes), so the shape can also be drawn and checked outside the game.
 */
public final class MotherTreeShape {
	public static final byte LEAVES = 1;
	public static final byte WOOD = 2;

	/** Shapes are reused while the chunks around one tree generate (each chunk asks for the same tree). */
	private static final Map<Long, MotherTreeShape> CACHE = new LinkedHashMap<>(16, 0.75F, true) {
		@Override
		protected boolean removeEldestEntry(Map.Entry<Long, MotherTreeShape> eldest) {
			return size() > 32;
		}
	};

	private final long seed;
	private final Map<Long, Byte> blocks = new HashMap<>();
	private int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, minZ = Integer.MAX_VALUE;
	private int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE, maxZ = Integer.MIN_VALUE;
	private int height;

	private MotherTreeShape(long seed) {
		this.seed = seed;
	}

	/** The tree for this seed (built once, then taken from a small cache). */
	public static MotherTreeShape of(long seed) {
		synchronized (CACHE) {
			MotherTreeShape shape = CACHE.get(seed);
			if (shape == null) {
				shape = new MotherTreeShape(seed);
				shape.build();
				CACHE.put(seed, shape);
			}
			return shape;
		}
	}

	// ------------------------------------------------------------------------------------------
	// Results
	// ------------------------------------------------------------------------------------------

	/** Calls {@code action} for every block: x, y, z relative to the base of the trunk, and {@link #WOOD} or {@link #LEAVES}. */
	public void forEach(BlockAction action) {
		for (Map.Entry<Long, Byte> entry : blocks.entrySet()) {
			long key = entry.getKey();
			action.accept(unpackX(key), unpackY(key), unpackZ(key), entry.getValue());
		}
	}

	public int blockCount() {
		return blocks.size();
	}

	/** Total height above the base (the top leaves). */
	public int height() {
		return height;
	}

	public int minX() { return minX; }
	public int minY() { return minY; }
	public int minZ() { return minZ; }
	public int maxX() { return maxX; }
	public int maxY() { return maxY; }
	public int maxZ() { return maxZ; }

	@FunctionalInterface
	public interface BlockAction {
		void accept(int x, int y, int z, byte type);
	}

	// ------------------------------------------------------------------------------------------
	// Building the tree
	// ------------------------------------------------------------------------------------------

	private void build() {
		Random random = new Random(seed);
		height = 70 + random.nextInt(26);                       // 70..95
		int trunkHeight = (int) (height * (0.60 + random.nextDouble() * 0.06));
		double baseRadius = 4.4 + random.nextDouble() * 1.1;     // trunk about 9-11 wide at the bottom
		double topRadius = 2.0 + random.nextDouble() * 0.6;

		// The trunk leans to one side and twists around a little (like a big old tree).
		double leanAngle = random.nextDouble() * Math.PI * 2;
		double leanAmount = 3 + random.nextDouble() * 4;
		double twistAmount = 2 + random.nextDouble() * 2;
		double twistTurns = 0.45 + random.nextDouble() * 0.35;
		double twistPhase = random.nextDouble() * Math.PI * 2;
		Trunk trunk = new Trunk(trunkHeight, leanAngle, leanAmount, twistAmount, twistTurns, twistPhase);

		// ---- trunk ----
		for (int y = -6; y <= trunkHeight; y++) {
			double t = Math.max(0, (double) y / trunkHeight);
			double radius = topRadius + (baseRadius - topRadius) * Math.pow(1 - t, 1.3);
			if (y < 9) {
				radius += Math.pow((9 - Math.max(y, 0)) / 9.0, 2) * 3.0;  // flared foot
			}
			double[] c = trunk.center(t);
			disc(c[0], y, c[2], radius, WOOD);
		}

		// ---- roots: spread over the ground, thick, then sink in near their ends ----
		int rootCount = 6 + random.nextInt(4);
		double rootStart = random.nextDouble() * Math.PI * 2;
		for (int i = 0; i < rootCount; i++) {
			double angle = rootStart + i * (Math.PI * 2 / rootCount) + (random.nextDouble() - 0.5) * 0.5;
			double length = 10 + random.nextDouble() * 6;           // with the foot: 32-40 across
			double startY = 1.5 + random.nextDouble() * 2.5;
			double wobble = (random.nextDouble() - 0.5) * 4;
			double dx = Math.cos(angle), dz = Math.sin(angle);
			double[] base = trunk.center(0);
			double reach0 = baseRadius * 0.7;
			double midX = 0, midY = 0, midZ = 0;
			for (double s = 0; s <= length; s += 0.5) {
				double f = s / length;
				double side = Math.sin(f * Math.PI) * wobble;
				double x = base[0] + dx * (reach0 + s) - dz * side;
				double z = base[2] + dz * (reach0 + s) + dx * side;
				double y = startY - s * 0.12 - f * f * f * 5;        // stays on the ground, dives in at the end
				ball(x, y, z, 3.0 - 2.2 * f, WOOD);
				if (Math.abs(f - 0.5) < 0.03) { midX = x; midY = y; midZ = z; }
			}
			if (random.nextInt(3) > 0) {                              // a smaller side root
				double sideAngle = angle + (random.nextBoolean() ? 0.8 : -0.8);
				line(midX, midY, midZ, midX + Math.cos(sideAngle) * 7, midY - 1.5, midZ + Math.sin(sideAngle) * 7, 1.4, 0.6, WOOD);
			}
		}

		// ---- canopy: big limbs with leaf pads, plus layers of leaves around the trunk ----
		double canopyBottom = 0.42;                                   // the leaves start at 42% of the height
		int limbCount = 6 + random.nextInt(3);
		double limbStart = random.nextDouble() * Math.PI * 2;
		for (int i = 0; i < limbCount; i++) {
			double along = canopyBottom + 0.38 * i / (limbCount - 1) + (random.nextDouble() - 0.5) * 0.05;
			double fromY = height * along;
			double[] from = trunk.center(Math.min(1, fromY / trunkHeight));
			double angle = limbStart + i * 2.39996 + (random.nextDouble() - 0.5) * 0.4;  // golden angle: all around
			double length = 9 + random.nextDouble() * 4 - (along - canopyBottom) * 6;     // lower limbs reach further
			double rise = 2 + random.nextDouble() * 4;
			double tx = from[0] + Math.cos(angle) * length, tz = from[2] + Math.sin(angle) * length;
			double ty = fromY + rise;
			curve(from[0], fromY, from[2], from[0] + Math.cos(angle) * length * 0.6, fromY + rise * 0.15,
					from[2] + Math.sin(angle) * length * 0.6, tx, ty, tz, 2.4, 1.2, WOOD);
			pad(tx, ty + 1.5, tz, 7 + random.nextDouble() * 2.5, 2.8 + random.nextDouble() * 1.2, random);

			// two side branches, each with a smaller pad
			for (int k = 0; k < 2; k++) {
				double sideAngle = angle + (k == 0 ? 1 : -1) * (0.7 + random.nextDouble() * 0.5);
				double at = 0.4 + random.nextDouble() * 0.3;
				double sx = from[0] + Math.cos(angle) * length * at, sz = from[2] + Math.sin(angle) * length * at;
				double sy = fromY + rise * at * 0.5;
				double sLen = 5 + random.nextDouble() * 3;
				double ex = sx + Math.cos(sideAngle) * sLen, ez = sz + Math.sin(sideAngle) * sLen, ey = sy + 1.5 + random.nextDouble() * 2.5;
				line(sx, sy, sz, ex, ey, ez, 1.3, 0.8, WOOD);
				pad(ex, ey + 1, ez, 5 + random.nextDouble() * 2, 2.2 + random.nextDouble() * 0.8, random);
			}
		}

		// layers ("tiers") of leaves around the trunk: this gives the flat, stacked look
		int tiers = 3 + random.nextInt(2);
		for (int i = 0; i < tiers; i++) {
			double frac = canopyBottom + 0.12 + (0.92 - canopyBottom - 0.12) * i / (tiers - 1);
			double ty = height * frac;
			double[] c = trunk.center(Math.min(1, ty / trunkHeight));
			double offset = 1.5 + random.nextDouble() * 3, a = random.nextDouble() * Math.PI * 2;
			double radius = (12.5 - i * 1.3) + random.nextDouble() * 1.5;      // wider low, narrower high
			pad(c[0] + Math.cos(a) * offset, ty, c[2] + Math.sin(a) * offset, radius, 3.2 + random.nextDouble() * 1.0, random);
		}

		// ---- top: the trunk goes on and ends in a big round-topped pad ----
		double[] top = trunk.center(1);
		double crownY = height - 5;
		line(top[0], trunkHeight, top[2], top[0], crownY - 2, top[2], topRadius, 1.2, WOOD);
		pad(top[0], crownY, top[2], 9 + random.nextDouble() * 2, 4.0 + random.nextDouble() * 0.8, random);
	}

	/** The middle of the trunk at height fraction t (0 = bottom, 1 = top). */
	private record Trunk(int height, double leanAngle, double leanAmount, double twistAmount, double twistTurns, double twistPhase) {
		double[] center(double t) {
			double lean = leanAmount * t * t;
			double a = twistPhase + Math.PI * 2 * twistTurns * t;
			double x = Math.cos(leanAngle) * lean + twistAmount * (Math.cos(a) - Math.cos(twistPhase));
			double z = Math.sin(leanAngle) * lean + twistAmount * (Math.sin(a) - Math.sin(twistPhase));
			return new double[] {x, t * height, z};
		}
	}

	/** A flat, wide clump of leaves, rounder on top and flatter underneath, with ragged edges. */
	private void pad(double cx, double cy, double cz, double radius, double halfHeight, Random random) {
		int r = (int) Math.ceil(radius);
		int h = (int) Math.ceil(halfHeight);
		for (int x = -r; x <= r; x++) {
			for (int z = -r; z <= r; z++) {
				for (int y = -h; y <= h; y++) {
					double vertical = y >= 0 ? y / halfHeight : y / (halfHeight * 0.7);
					double d = (x * x + z * z) / (radius * radius) + vertical * vertical;
					int bx = (int) Math.floor(cx + x), by = (int) Math.floor(cy + y), bz = (int) Math.floor(cz + z);
					if (d <= 1.0 - (d > 0.55 ? noise(bx, by, bz) * 0.35 : 0)) {
						put(bx, by, bz, LEAVES);
					}
				}
			}
		}
		// a few hanging bits under the pad
		int hanging = 3 + random.nextInt(4);
		for (int i = 0; i < hanging; i++) {
			double a = random.nextDouble() * Math.PI * 2, dist = random.nextDouble() * radius * 0.8;
			int hx = (int) Math.floor(cx + Math.cos(a) * dist), hz = (int) Math.floor(cz + Math.sin(a) * dist);
			int len = 1 + random.nextInt(3);
			for (int k = 1; k <= len; k++) {
				put(hx, (int) Math.floor(cy - halfHeight * 0.7) - k, hz, LEAVES);
			}
		}
	}

	/** A deterministic 0..1 value per block, for ragged leaf edges (same seed = same edges). */
	private double noise(int x, int y, int z) {
		long h = seed ^ (x * 341873128712L) ^ (y * 132897987541L) ^ (z * 6364136223846793005L);
		h ^= h >>> 33;
		h *= 0xff51afd7ed558ccdL;
		h ^= h >>> 33;
		return (h >>> 11) * 0x1.0p-53;
	}

	private void disc(double cx, int y, double cz, double radius, byte type) {
		int r = (int) Math.ceil(radius);
		for (int x = -r; x <= r; x++) {
			for (int z = -r; z <= r; z++) {
				int bx = (int) Math.floor(cx + x), bz = (int) Math.floor(cz + z);
				double ddx = bx + 0.5 - cx, ddz = bz + 0.5 - cz;
				if (ddx * ddx + ddz * ddz <= radius * radius) {
					put(bx, y, bz, type);
				}
			}
		}
	}

	private void ball(double cx, double cy, double cz, double radius, byte type) {
		radius = Math.max(radius, 0.6);
		int r = (int) Math.ceil(radius);
		for (int x = -r; x <= r; x++) {
			for (int y = -r; y <= r; y++) {
				for (int z = -r; z <= r; z++) {
					int bx = (int) Math.floor(cx + x), by = (int) Math.floor(cy + y), bz = (int) Math.floor(cz + z);
					double ddx = bx + 0.5 - cx, ddy = by + 0.5 - cy, ddz = bz + 0.5 - cz;
					if (ddx * ddx + ddy * ddy + ddz * ddz <= radius * radius) {
						put(bx, by, bz, type);
					}
				}
			}
		}
	}

	/** A straight branch that gets thinner from r0 to r1. */
	private void line(double x0, double y0, double z0, double x1, double y1, double z1, double r0, double r1, byte type) {
		double length = Math.sqrt((x1 - x0) * (x1 - x0) + (y1 - y0) * (y1 - y0) + (z1 - z0) * (z1 - z0));
		int steps = Math.max(1, (int) Math.ceil(length * 2));
		for (int i = 0; i <= steps; i++) {
			double f = (double) i / steps;
			ball(x0 + (x1 - x0) * f, y0 + (y1 - y0) * f, z0 + (z1 - z0) * f, r0 + (r1 - r0) * f, type);
		}
	}

	/** A curved branch through a control point (quadratic curve). */
	private void curve(double x0, double y0, double z0, double cx, double cy, double cz, double x1, double y1, double z1,
			double r0, double r1, byte type) {
		double approx = Math.sqrt((x1 - x0) * (x1 - x0) + (y1 - y0) * (y1 - y0) + (z1 - z0) * (z1 - z0));
		int steps = Math.max(2, (int) Math.ceil(approx * 2.5));
		for (int i = 0; i <= steps; i++) {
			double f = (double) i / steps, g = 1 - f;
			double x = g * g * x0 + 2 * g * f * cx + f * f * x1;
			double y = g * g * y0 + 2 * g * f * cy + f * f * y1;
			double z = g * g * z0 + 2 * g * f * cz + f * f * z1;
			ball(x, y, z, r0 + (r1 - r0) * f, type);
		}
	}

	/** Wood always wins over leaves. */
	private void put(int x, int y, int z, byte type) {
		long key = pack(x, y, z);
		Byte old = blocks.get(key);
		if (old == null || type > old) {
			blocks.put(key, type);
			minX = Math.min(minX, x); minY = Math.min(minY, y); minZ = Math.min(minZ, z);
			maxX = Math.max(maxX, x); maxY = Math.max(maxY, y); maxZ = Math.max(maxZ, z);
		}
	}

	private static long pack(int x, int y, int z) {
		return ((long) (x & 0x3FFFFF) << 42) | ((long) (y & 0xFFFFF) << 22) | (z & 0x3FFFFF);
	}

	private static int unpackX(long key) { return (int) (key << 0 >> 42); }
	private static int unpackY(long key) { return (int) (key << 22 >> 44); }
	private static int unpackZ(long key) { return (int) (key << 42 >> 42); }
}
