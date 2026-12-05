package net.more.apples.structure.structures.mother_apple_tree;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * The shape of one Mother Apple Tree: a bare trunk of about 250 blocks (340-375 with the crown), 55-85 wide, very long limbs with separate bushes of
 * leaves (sky shows between them), and roots reaching far out and deep into the stone. Positions are relative to the middle of the trunk at ground level.
 *
 * <p>The tree has millions of blocks, so they are never all kept in memory. The shape is a list of parts (branch
 * pieces, root pieces, leaf clumps), and {@link #forEachIn} works out the blocks of one area (one chunk) at a time.
 *
 * <p>A branch or root that grows out of another one is always thinner than the one it grows from.
 *
 * <p>Plain Java on purpose (no Minecraft classes), so {@code tools/MotherAppleTreePreview.java} can draw it.
 */
public final class MotherAppleTreeShape {
	/** Block types: {@link #WOOD}, or for leaves their distance to the wood, 1..{@link #MAX_DISTANCE}. */
	public static final byte WOOD = 100;
	/** Leaves this far from wood are still alive; one step more and they decay. */
	public static final int MAX_DISTANCE = 23;

	/** The trunk (up to where it splits) and the crown above it, before any shortening. */
	private static final int MIN_TRUNK = 240, TRUNK_SPREAD = 20, MIN_CROWN = 100, CROWN_SPREAD = 15;
	/** Where less room than MIN_HEIGHT is left under the world's ceiling, no tree grows. */
	public static final int MIN_HEIGHT = 150;
	public static final int MAX_HEIGHT = MIN_TRUNK + TRUNK_SPREAD + MIN_CROWN + CROWN_SPREAD;
	/**
	 * Farthest a block may be from the middle. The sapling and /place build all of it. World generation can only build
	 * a structure up to 8 chunks (about 128 blocks) from its start chunk: if the tree is ever given a biome, the
	 * outer part would be cut off there.
	 */
	public static final int MAX_REACH = 244;

	private static final Map<String, MotherAppleTreeShape> CACHE = new LinkedHashMap<>(16, 0.75F, true) {
		@Override
		protected boolean removeEldestEntry(Map.Entry<String, MotherAppleTreeShape> eldest) {
			return size() > 8;
		}
	};

	/** A piece of branch or root: a line from a to b, getting thinner from radius ra to rb. */
	private record Cone(double ax, double ay, double az, double bx, double by, double bz, double ra, double rb) {
	}

	/** A solid, flattened ball of leaves with a ragged edge, and the twigs inside it that keep its leaves alive. */
	private record Clump(double x, double y, double z, double rh, double rv, List<Cone> twigs) {
	}

	private record Point(double x, double y, double z, double radius) {
	}

	private final long seed;
	private final int height;
	private final int forkY;
	private final double baseRadius;
	private final double ridgePhase;
	private final int ridges;
	private final double crownY, crownRadius;

	private final List<Cone> cones = new ArrayList<>();
	private final List<Clump> clumps = new ArrayList<>();
	private int minY = -16, maxY;
	/** The lowest leaf. */
	private int crownLow = Integer.MAX_VALUE;
	private java.lang.ref.SoftReference<byte[]> leafField = new java.lang.ref.SoftReference<>(null);
	private java.util.concurrent.CompletableFuture<byte[]> leafWork;
	/** Marks a leaf while its distance is not known yet. */
	private static final byte LEAF = -1;

	public static MotherAppleTreeShape of(long seed, int heightLimit) {
		synchronized (CACHE) {
			return CACHE.computeIfAbsent(seed + ":" + heightLimit, key -> new MotherAppleTreeShape(seed, heightLimit));
		}
	}

	private MotherAppleTreeShape(long seed, int heightLimit) {
		this.seed = seed;
		Random random = new Random(seed);
		int trunk = MIN_TRUNK + random.nextInt(TRUNK_SPREAD + 1);          // 240..260
		int crown = MIN_CROWN + random.nextInt(CROWN_SPREAD + 1);          // 100..115
		height = Math.min(trunk + crown, heightLimit);                     // shorter where the ceiling is near
		baseRadius = (55 + random.nextInt(31)) / 2.0;           // trunk 55..85 wide
		forkY = height * trunk / (trunk + crown);                          // where the trunk splits
		ridges = 7 + random.nextInt(5);
		ridgePhase = random.nextDouble() * Math.PI * 2;
		crownRadius = 200 + random.nextInt(16);                  // limbs reach out this far
		crownY = forkY + (height - forkY) * 0.35;
		maxY = forkY;

		branches(random);
		roots(random);
	}

	public int height() { return height; }
	public double trunkWidth() { return baseRadius * 2; }
	public int minY() { return minY; }
	public int maxY() { return maxY; }

	// ------------------------------------------------------------------------------------------
	// Branches and leaves
	// ------------------------------------------------------------------------------------------

	private void branches(Random random) {
		double forkRadius = trunkRadius(forkY);
		int limbs = 14 + random.nextInt(3);
		double start = random.nextDouble() * Math.PI * 2;
		for (int i = 0; i < limbs; i++) {
			double angle = start + i * Math.PI * 2 / limbs + (random.nextDouble() - 0.5) * 0.25;
			double up = 0.08 + (i % 3) * 0.36 + random.nextDouble() * 0.15;     // low, middle and high limbs
			double[] from = {Math.cos(angle) * forkRadius * 0.35, forkY - random.nextDouble() * (height - forkY) * 0.19,
					Math.sin(angle) * forkRadius * 0.35};
			grow(random, from, dome(angle, up, 0.88 + random.nextDouble() * 0.1), forkRadius * (0.36 + random.nextDouble() * 0.1), 0);
		}
		// the trunk goes on up to the top of the crown
		grow(random, new double[] {0, forkY - 4, 0}, new double[] {(random.nextDouble() - 0.5) * 20, height - 16,
				(random.nextDouble() - 0.5) * 20}, forkRadius * 0.55, 0);
		// a few shorter limbs fill the high middle of the crown
		for (int i = 0; i < 5; i++) {
			double angle = start + i * Math.PI * 2 / 5 + 0.3;
			grow(random, new double[] {0, forkY, 0}, dome(angle, 0.95 + random.nextDouble() * 0.2, 0.72), forkRadius * 0.32, 0);
		}
	}

	/** A point in the crown: around by {@code angle}, up by {@code up} (radians), {@code far} of the way out. */
	private double[] dome(double angle, double up, double far) {
		double out = Math.cos(up) * crownRadius * far;
		return new double[] {Math.cos(angle) * out, crownY + Math.sin(up) * (height - crownY) * far, Math.sin(angle) * out};
	}

	/** One branch with a gentle curve, then its smaller side branches. */
	private void grow(Random random, double[] from, double[] to, double radius, int level) {
		double length = distance(from, to);
		double[] control = {from[0] + (to[0] - from[0]) * 0.6 + (random.nextDouble() - 0.5) * length * 0.25,
				from[1] + (to[1] - from[1]) * 0.25 + (random.nextDouble() - 0.5) * length * 0.2,
				from[2] + (to[2] - from[2]) * 0.6 + (random.nextDouble() - 0.5) * length * 0.25};
		int steps = Math.max(3, (int) (length / 8));
		List<Point> path = new ArrayList<>();
		for (int i = 0; i <= steps; i++) {
			double f = (double) i / steps, g = 1 - f;
			path.add(new Point(g * g * from[0] + 2 * g * f * control[0] + f * f * to[0],
					g * g * from[1] + 2 * g * f * control[1] + f * f * to[1],
					g * g * from[2] + 2 * g * f * control[2] + f * f * to[2],
					radius * (1 - 0.45 * f)));
		}
		addPath(path);

		// a bush of leaves at every branch end
		leaves(random, to[0], to[1], to[2], to[0], to[1], to[2]);
		if (level < 2) {
			leaves(random, to[0] + (random.nextDouble() - 0.5) * 18, to[1] - 2 + random.nextDouble() * 6,
					to[2] + (random.nextDouble() - 0.5) * 18, to[0], to[1], to[2]);
		}
		if (level >= 2) {
			return;
		}
		int children = level == 0 ? 4 : 2;
		for (int c = 0; c < children; c++) {
			Point at = path.get(1 + (int) ((path.size() - 2) * (0.35 + 0.6 * (c + random.nextDouble()) / children)));
			double childRadius = at.radius * (0.45 + random.nextDouble() * 0.18);       // always thinner
			if (childRadius < 0.8) {
				continue;
			}
			double angle = Math.atan2(to[2] - from[2], to[0] - from[0]) + (c % 2 == 0 ? 1 : -1) * (0.55 + random.nextDouble() * 0.5);
			double childLength = length * (0.34 + random.nextDouble() * 0.16);
			double[] end = {at.x + Math.cos(angle) * childLength, at.y + childLength * (random.nextDouble() * 0.6 - 0.05),
					at.z + Math.sin(angle) * childLength};
			keepInCrown(end);
			grow(random, new double[] {at.x, at.y, at.z}, end, childRadius, level + 1);
		}
	}

	private void keepInCrown(double[] p) {
		double limit = crownRadius - 16, out = Math.hypot(p[0], p[2]);
		if (out > limit) {
			p[0] *= limit / out;
			p[2] *= limit / out;
		}
		p[1] = Math.min(p[1], height - 14);
	}

	private void leaves(Random random, double x, double y, double z, double branchX, double branchY, double branchZ) {
		double rh = 19 + random.nextDouble() * 6, rv = 11 + random.nextDouble() * 4;   // radius across and up
		double out = Math.hypot(x, z), limit = MAX_REACH - rh;
		if (out > limit) {
			x *= limit / out;
			z *= limit / out;
		}
		y = Math.min(y, height - rv);
		// thin twigs from the middle outwards, so that no leaf is too far from wood (leaves decay when it is cut)
		List<Cone> twigs = new ArrayList<>();
		for (int i = 0; i < 8; i++) {
			double a = i * Math.PI / 4 + random.nextDouble() * 0.4, far = rh * 0.66;
			double lift = (i % 2 == 0 ? 0.35 : -0.15) * rv;
			twigs.add(new Cone(x, y, z, x + Math.cos(a) * far, y + lift, z + Math.sin(a) * far, 0.9, 0.7));
		}
		// and one to the end of the branch the clump hangs on
		twigs.add(new Cone(branchX, branchY, branchZ, x, y, z, 0.9, 0.9));
		cones.addAll(twigs);
		clumps.add(new Clump(x, y, z, rh, rv, twigs));
		crownLow = Math.min(crownLow, (int) Math.floor(y - rv));
		maxY = Math.max(maxY, (int) Math.ceil(y + rv));
	}

	// ------------------------------------------------------------------------------------------
	// Roots
	// ------------------------------------------------------------------------------------------

	private void roots(Random random) {
		int count = 10 + random.nextInt(4);
		double start = random.nextDouble() * Math.PI * 2;
		for (int i = 0; i < count; i++) {
			double angle = start + i * Math.PI * 2 / count + (random.nextDouble() - 0.5) * 0.3;
			double reach = 130 + random.nextDouble() * 22;            // 130..152 from the middle
			double radius = baseRadius * (0.19 + random.nextDouble() * 0.09);
			double startY = 14 + random.nextDouble() * 16;
			double wobble = (random.nextDouble() - 0.5) * 24;
			double from = baseRadius * 0.55;
			double depth = 16 + random.nextDouble() * 14;
			List<Point> path = new ArrayList<>();
			for (int s = 0; s <= 20; s++) {
				double f = s / 20.0;
				double out = from + (reach - from) * f;
				double side = Math.sin(f * Math.PI * 2) * wobble * f;
				double y = 2 + startY * Math.pow(1 - f, 1.8) - depth * Math.pow(f, 5) + Math.sin(f * 11 + i) * 1.5;
				path.add(new Point(Math.cos(angle) * out - Math.sin(angle) * side, y,
						Math.sin(angle) * out + Math.cos(angle) * side, radius * (1 - 0.8 * f)));
			}
			addPath(path);
			for (int c = 0; c < 4; c++) {
				// down into the stone, the side roots about as deep as the ones under the trunk
				deepRoot(random, path.get(4 + c * 4), angle + (random.nextDouble() - 0.5) * 1.2,
						c < 3 ? 70 + random.nextDouble() * 40 : 60 + random.nextDouble() * 30, 0.62, 1);
				sideRoot(random, path.get(4 + c * 4), angle + (c % 2 == 0 ? 1 : -1) * (0.5 + random.nextDouble() * 0.6),
						26 + random.nextDouble() * 24, 1);
			}
		}
		// big roots going down from under the trunk, 60-100 blocks deep
		int taps = 7 + random.nextInt(4);
		for (int i = 0; i < taps; i++) {
			double angle = start + i * Math.PI * 2 / taps + random.nextDouble() * 0.4;
			double out = i == 0 ? 0 : baseRadius * (0.25 + random.nextDouble() * 0.45);
			Point top = new Point(Math.cos(angle) * out, 2, Math.sin(angle) * out, baseRadius * (0.3 + random.nextDouble() * 0.1));
			deepRoot(random, top, angle, 60 + random.nextDouble() * 40, 0.85, 0);
		}
	}

	/** A root that winds its way down, with thinner roots branching off. {@code thickness}: share of {@code at}'s radius. */
	private void deepRoot(Random random, Point at, double angle, double depth, double thickness, int level) {
		double radius = at.radius * thickness;                                   // always thinner
		if (radius < 0.7) {
			return;
		}
		int steps = Math.max(6, (int) (depth / 5));
		double x = at.x, y = at.y, z = at.z, heading = angle;
		List<Point> path = new ArrayList<>();
		path.add(new Point(x, y, z, radius));
		for (int s = 1; s <= steps; s++) {
			heading += (random.nextDouble() - 0.5) * 1.7;
			double sideways = depth / steps * (0.35 + random.nextDouble() * 0.7);
			x += Math.cos(heading) * sideways;
			z += Math.sin(heading) * sideways;
			double out = Math.hypot(x, z), limit = MAX_REACH - 6;
			if (out > limit) {
				x *= limit / out;
				z *= limit / out;
			}
			y -= depth / steps * (0.6 + random.nextDouble() * 0.8);
			path.add(new Point(x, y, z, radius * (1 - 0.8 * s / steps)));
		}
		addPath(path);
		if (level < 2) {
			for (int c = 1; c <= 3; c++) {
				deepRoot(random, path.get(c * steps / 4), heading + c * 2.1, depth * (0.3 + random.nextDouble() * 0.2),
						0.5 + random.nextDouble() * 0.15, level + 1);
			}
		}
	}

	private void sideRoot(Random random, Point at, double angle, double length, int level) {
		double radius = at.radius * (0.5 + random.nextDouble() * 0.15);          // always thinner
		if (radius < 0.7) {
			return;
		}
		List<Point> path = new ArrayList<>();
		for (int s = 0; s <= 8; s++) {
			double f = s / 8.0;
			double x = at.x + Math.cos(angle) * length * f, z = at.z + Math.sin(angle) * length * f;
			double out = Math.hypot(x, z), limit = MAX_REACH - 5;
			if (out > limit) {
				x *= limit / out;
				z *= limit / out;
			}
			path.add(new Point(x, at.y - 7 * f * f * f + Math.sin(f * 7 + angle) * 1.2, z, radius * (1 - 0.65 * f)));
		}
		addPath(path);
		if (level < 2) {
			sideRoot(random, path.get(4), angle + (random.nextBoolean() ? 0.9 : -0.9), length * 0.55, level + 1);
		}
	}

	private void addPath(List<Point> path) {
		for (int i = 1; i < path.size(); i++) {
			Point a = path.get(i - 1), b = path.get(i);
			cones.add(new Cone(a.x, a.y, a.z, b.x, b.y, b.z, a.radius, b.radius));
			minY = Math.min(minY, (int) Math.floor(Math.min(a.y - a.radius, b.y - b.radius)));
			maxY = Math.max(maxY, (int) Math.ceil(Math.max(a.y + a.radius, b.y + b.radius)));
		}
	}

	// ------------------------------------------------------------------------------------------
	// Blocks of one area
	// ------------------------------------------------------------------------------------------

	@FunctionalInterface
	public interface BlockAction {
		void accept(int x, int y, int z, byte type);
	}

	/** Every block of the tree with x in x0..x1 and z in z0..z1 (relative to the tree, both ends included). */
	public void forEachIn(int x0, int z0, int x1, int z1, BlockAction action) {
		forEachIn(x0, z0, x1, z1, minY, maxY, action);
	}

	/** The same, only the blocks with y in y0..y1. */
	public void forEachIn(int x0, int z0, int x1, int z1, int y0, int y1, BlockAction action) {
		forEachIn(x0, z0, x1, z1, y0, y1, true, action);
	}

	/** Only the wood: never needs the leaf distances (which take a while the first time). */
	public void forEachWoodIn(int x0, int z0, int x1, int z1, int y0, int y1, BlockAction action) {
		forEachIn(x0, z0, x1, z1, y0, y1, false, action);
	}

	/** Whether there can be any wood (or leaves) in this box. Cheap, and never says no wrongly. */
	public boolean mayHaveBlocks(int x0, int z0, int x1, int z1, int y0, int y1, boolean wood) {
		if (x1 < -MAX_REACH || x0 > MAX_REACH || z1 < -MAX_REACH || z0 > MAX_REACH || y1 < minY || y0 > maxY) {
			return false;
		}
		if (!wood) {
			for (Clump c : clumps) {
				if (c.x + c.rh >= x0 && c.x - c.rh <= x1 + 1 && c.z + c.rh >= z0 && c.z - c.rh <= z1 + 1
						&& c.y + c.rv >= y0 && c.y - c.rv <= y1 + 1) {
					return true;
				}
			}
			return false;
		}
		int trunk = (int) (baseRadius * 1.15) + 1;
		if (x1 >= -trunk && x0 <= trunk && z1 >= -trunk && z0 <= trunk && y0 <= forkY) {
			return true;
		}
		for (Cone c : cones) {
			double r = Math.max(0.75, Math.max(c.ra, c.rb)) + 1;
			if (Math.max(c.ax, c.bx) + r >= x0 && Math.min(c.ax, c.bx) - r <= x1 && Math.max(c.az, c.bz) + r >= z0
					&& Math.min(c.az, c.bz) - r <= z1 && Math.max(c.ay, c.by) + r >= y0 && Math.min(c.ay, c.by) - r <= y1) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Starts working out the leaf distances on another thread (if not done or under way) and keeps them until
	 * {@link #releaseLeaves}. True when they are there.
	 */
	public synchronized boolean startLeaves() {
		if (leafWork == null) {
			leafWork = java.util.concurrent.CompletableFuture.supplyAsync(this::computeLeaves);
		}
		return leafWork.isDone();
	}

	public synchronized void releaseLeaves() {
		leafWork = null;
	}

	private void forEachIn(int x0, int z0, int x1, int z1, int y0, int y1, boolean withLeaves, BlockAction action) {
		int low = Math.max(y0, minY), high = Math.min(y1, maxY);
		x0 = Math.max(x0, -MAX_REACH);
		z0 = Math.max(z0, -MAX_REACH);
		x1 = Math.min(x1, MAX_REACH);
		z1 = Math.min(z1, MAX_REACH);
		if (x0 > x1 || z0 > z1 || low > high) {
			return;
		}
		int w = x1 - x0 + 1, d = z1 - z0 + 1, h = high - low + 1;
		byte[] area = rasterize(x0, z0, x1, z1, low, high);
		byte[] distances = null;
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				int column = ((x - x0) * d + (z - z0)) * h;
				for (int y = 0; y < h; y++) {
					byte type = area[column + y];
					if (type == WOOD) {
						action.accept(x, y + low, z, WOOD);
					} else if (type != 0 && withLeaves) {
						if (distances == null) {
							distances = leafDistances();
						}
						action.accept(x, y + low, z, leafDistance(distances, x, y + low, z));
					}
				}
			}
		}
	}

	/** The blocks of an area: 0 nothing, {@link #WOOD}, or {@link #LEAF}. Column by column (x, z), bottom to top. */
	private byte[] rasterize(int x0, int z0, int x1, int z1, int low, int high) {
		int w = x1 - x0 + 1, d = z1 - z0 + 1, h = high - low + 1;
		byte[] area = new byte[w * d * h];

		for (Clump c : clumps) {
			for (int x = Math.max(x0, floor(c.x - c.rh)); x <= Math.min(x1, floor(c.x + c.rh)); x++) {
				for (int z = Math.max(z0, floor(c.z - c.rh)); z <= Math.min(z1, floor(c.z + c.rh)); z++) {
					double flat = ((x + 0.5 - c.x) * (x + 0.5 - c.x) + (z + 0.5 - c.z) * (z + 0.5 - c.z)) / (c.rh * c.rh);
					if (flat > 1) {
						continue;
					}
					for (int y = Math.max(low, floor(c.y - c.rv)); y <= Math.min(high, floor(c.y + c.rv)); y++) {
						double up = (y + 0.5 - c.y) / (y + 0.5 > c.y ? c.rv : c.rv * 0.65);
						double dist = flat + up * up;
						if (dist <= 0.8 || dist <= 1 - noise(x, y, z) * 0.2) {     // ragged only at the very edge
							area[((x - x0) * d + (z - z0)) * h + y - low] = LEAF;
						}
					}
				}
			}
		}

		for (Cone c : cones) {
			double r = Math.max(c.ra, c.rb);
			int fromX = Math.max(x0, floor(Math.min(c.ax, c.bx) - r)), toX = Math.min(x1, floor(Math.max(c.ax, c.bx) + r));
			int fromZ = Math.max(z0, floor(Math.min(c.az, c.bz) - r)), toZ = Math.min(z1, floor(Math.max(c.az, c.bz) + r));
			if (fromX > toX || fromZ > toZ) {
				continue;
			}
			double dx = c.bx - c.ax, dy = c.by - c.ay, dz = c.bz - c.az;
			double lengthSq = Math.max(1.0E-6, dx * dx + dy * dy + dz * dz);
			for (int x = fromX; x <= toX; x++) {
				for (int z = fromZ; z <= toZ; z++) {
					for (int y = Math.max(low, floor(Math.min(c.ay, c.by) - r)); y <= Math.min(high, floor(Math.max(c.ay, c.by) + r)); y++) {
						double px = x + 0.5 - c.ax, py = y + 0.5 - c.ay, pz = z + 0.5 - c.az;
						double t = Math.max(0, Math.min(1, (px * dx + py * dy + pz * dz) / lengthSq));
						double ex = px - dx * t, ey = py - dy * t, ez = pz - dz * t;
						double radius = Math.max(0.75, c.ra + (c.rb - c.ra) * t);
						if (ex * ex + ey * ey + ez * ez <= radius * radius) {
							area[((x - x0) * d + (z - z0)) * h + y - low] = WOOD;
						}
					}
				}
			}
		}

		trunk(area, x0, z0, x1, z1, d, h, low, high);
		return area;
	}

	// ------------------------------------------------------------------------------------------
	// Leaf distances
	// ------------------------------------------------------------------------------------------

	/**
	 * Works out every leaf's distance to wood, the way the game counts it: steps from block to block through leaves.
	 * It must be exact (each leaf one more than its nearest neighbour), or cutting wood is not passed on from leaf to
	 * leaf and they never decay. Takes about a second and some 30 MB (see {@link #startLeaves}).
	 */
	private byte[] computeLeaves() {
		int side = 2 * MAX_REACH + 1, tall = maxY - crownLow + 1;
		byte[] field = rasterize(-MAX_REACH, -MAX_REACH, MAX_REACH, MAX_REACH, crownLow, maxY);
		int[] queue = new int[1 << 16];
		int count = 0;
		for (int i = 0; i < field.length; i++) {
			if (field[i] == WOOD) {
				if (count == queue.length) {
					queue = java.util.Arrays.copyOf(queue, count * 2);
				}
				queue[count++] = i;
			}
		}
		for (int distance = 1; distance <= MAX_DISTANCE && count > 0; distance++) {
			int[] next = new int[1 << 16];
			int found = 0;
			for (int q = 0; q < count; q++) {
				int at = queue[q];
				int y = at % tall, z = at / tall % side, x = at / tall / side;
				int[] around = {y > 0 ? at - 1 : -1, y < tall - 1 ? at + 1 : -1, z > 0 ? at - tall : -1,
						z < side - 1 ? at + tall : -1, x > 0 ? at - tall * side : -1, x < side - 1 ? at + tall * side : -1};
				for (int n : around) {
					if (n >= 0 && field[n] == LEAF) {
						field[n] = (byte) distance;
						if (found == next.length) {
							next = java.util.Arrays.copyOf(next, found * 2);
						}
						next[found++] = n;
					}
				}
			}
			queue = next;
			count = found;
		}
		return field;
	}

	/** The distances: the ones held for a growing tree, or kept as long as memory allows (world generation). */
	private byte[] leafDistances() {
		java.util.concurrent.CompletableFuture<byte[]> work;
		synchronized (this) {
			work = leafWork;
		}
		if (work != null) {
			return work.join();
		}
		synchronized (this) {
			byte[] field = leafField.get();
			if (field == null) {
				field = computeLeaves();
				leafField = new java.lang.ref.SoftReference<>(field);
			}
			return field;
		}
	}

	/** 1..{@link #MAX_DISTANCE}; a leaf no path reaches gets the largest. */
	private byte leafDistance(byte[] distances, int x, int y, int z) {
		int side = 2 * MAX_REACH + 1, tall = maxY - crownLow + 1;
		byte value = distances[((x + MAX_REACH) * side + z + MAX_REACH) * tall + y - crownLow];
		return value > 0 && value <= MAX_DISTANCE ? value : (byte) MAX_DISTANCE;
	}

	/** Trunk radius at height y: widest at the ground, with a flared foot. */
	private double trunkRadius(int y) {
		double t = Math.max(0, Math.min(1, (double) y / forkY));
		return baseRadius * (0.66 + 0.34 * Math.pow(1 - t, 2.5));
	}

	/** The solid trunk, with deep ridges in the bark and an uneven underside. */
	private void trunk(byte[] area, int x0, int z0, int x1, int z1, int d, int h, int low, int high) {
		int reach = (int) (baseRadius * 1.15) + 1;
		for (int x = Math.max(x0, -reach); x <= Math.min(x1, reach); x++) {
			for (int z = Math.max(z0, -reach); z <= Math.min(z1, reach); z++) {
				double out = Math.hypot(x + 0.5, z + 0.5), angle = Math.atan2(z + 0.5, x + 0.5);
				int bottom = Math.max(low, -1 - (int) (noise(x, 0, z) * 8));
				for (int y = bottom; y <= Math.min(forkY, high); y++) {
					double ridge = 1 + 0.07 * Math.sin(angle * ridges + ridgePhase + y * 0.018)
							+ 0.035 * Math.sin(angle * (ridges * 2 + 3) - y * 0.03);
					double dome = y > forkY - 12 ? (y - (forkY - 12)) * 0.9 : 0;       // rounded off at the fork
					if (out <= trunkRadius(y) * ridge - dome) {
						area[((x - x0) * d + (z - z0)) * h + y - low] = WOOD;
					}
				}
			}
		}
	}

	private double noise(int x, int y, int z) {
		long n = seed ^ (x * 341873128712L) ^ (y * 132897987541L) ^ (z * 6364136223846793005L);
		n ^= n >>> 33;
		n *= 0xff51afd7ed558ccdL;
		n ^= n >>> 33;
		return (n >>> 11) * 0x1.0p-53;
	}

	private static int floor(double value) {
		return (int) Math.floor(value);
	}

	private static double distance(double[] a, double[] b) {
		return Math.sqrt((a[0] - b[0]) * (a[0] - b[0]) + (a[1] - b[1]) * (a[1] - b[1]) + (a[2] - b[2]) * (a[2] - b[2]));
	}
}
