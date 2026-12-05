import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

import net.more.apples.structure.structures.ancient_tree.AncientTreeShape;
import net.more.apples.structure.structures.hollow_veil_apple_tree.HollowVeilAppleTreeShape;
import net.more.apples.structure.structures.primordial_apple_tree.PrimordialAppleTreeShape;

/**
 * Draws a Primordial Apple Tree or an Ancient Apple Tree from the front, the side and the top, without starting the game.
 * Build first (gradlew compileJava), then: java -cp build/classes/java/main tools/TreePreview.java [seed] [ancient|hollow]
 * The picture goes to build/tree-preview/tree-SEED.png (ancient-SEED.png, hollow-SEED.png). The line in the side views is ground level.
 */
public class TreePreview {
	private static final int SCALE = 6, GAP = 40, TOP = 24;

	public static void main(String[] args) throws Exception {
		long seed = args.length > 0 ? Long.parseLong(args[0]) : new java.util.Random().nextLong();
		boolean ancient = args.length > 1 && args[1].equals("ancient");
		boolean hollow = args.length > 1 && args[1].equals("hollow");
		Tree tree = hollow ? Tree.of(HollowVeilAppleTreeShape.of(seed)) : ancient ? Tree.of(AncientTreeShape.of(seed)) : Tree.of(PrimordialAppleTreeShape.of(seed));

		int width = tree.maxX() - tree.minX() + 1, depth = tree.maxZ() - tree.minZ() + 1;
		int tall = tree.maxY() - tree.minY() + 1;
		int frontW = width * SCALE, sideW = depth * SCALE, topW = width * SCALE;
		int imageW = GAP * 4 + frontW + sideW + topW;
		int imageH = GAP * 2 + Math.max(tall, depth) * SCALE;

		BufferedImage image = new BufferedImage(imageW, imageH, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = image.createGraphics();
		g.setColor(new Color(190, 215, 245));
		g.fillRect(0, 0, imageW, imageH);

		int frontX = GAP, sideX = frontX + frontW + GAP, topX = sideX + sideW + GAP;
		// front (looking north) and side (looking west): draw far blocks first so near ones cover them
		view(g, tree, frontX, (x, y, z) -> new int[] {x - tree.minX(), tree.maxY() - y, z - tree.minZ()}, depth);
		view(g, tree, sideX, (x, y, z) -> new int[] {tree.maxZ() - z, tree.maxY() - y, x - tree.minX()}, width);
		view(g, tree, topX, (x, y, z) -> new int[] {x - tree.minX(), z - tree.minZ(), y - tree.minY()}, tall);

		g.setColor(new Color(110, 80, 40));
		int ground = TOP + (tree.maxY() + 1) * SCALE;
		g.fillRect(frontX, ground, frontW, 2);
		g.fillRect(sideX, ground, sideW, 2);

		g.setColor(Color.BLACK);
		g.drawString("FRONT", frontX, 16);
		g.drawString("SIDE", sideX, 16);
		g.drawString("TOP", topX, 16);
		g.drawString("seed " + seed + "   height " + (tree.maxY() + 1) + "   " + width + " x " + depth
				+ "   below ground " + -tree.minY(), GAP, imageH - 12);
		g.dispose();

		File file = new File("build/tree-preview/" + (hollow ? "hollow-" : ancient ? "ancient-" : "tree-") + seed + ".png");
		file.getParentFile().mkdirs();
		ImageIO.write(image, "png", file);
		System.out.println(file.getAbsolutePath());
	}

	/** Either shape, with the primordial apple tree's block types. */
	private record Tree(java.util.function.Consumer<PrimordialAppleTreeShape.BlockAction> blocks,
			int minX, int maxX, int minY, int maxY, int minZ, int maxZ) {
		void forEach(PrimordialAppleTreeShape.BlockAction action) {
			blocks.accept(action);
		}

		static Tree of(PrimordialAppleTreeShape s) {
			return new Tree(s::forEach, s.minX(), s.maxX(), s.minY(), s.maxY(), s.minZ(), s.maxZ());
		}

		static Tree of(HollowVeilAppleTreeShape s) {
			return new Tree(action -> s.forEach((x, y, z, type) -> action.accept(x, y, z,
					type == HollowVeilAppleTreeShape.WOOD ? PrimordialAppleTreeShape.WOOD : PrimordialAppleTreeShape.LEAVES)),
					s.minX(), s.maxX(), s.minY(), s.maxY(), s.minZ(), s.maxZ());
		}

		static Tree of(AncientTreeShape s) {
			return new Tree(action -> s.forEach((x, y, z, type) -> action.accept(x, y, z,
					AncientTreeShape.isLog(type) ? PrimordialAppleTreeShape.WOOD : PrimordialAppleTreeShape.LEAVES)),
					s.minX(), s.maxX(), s.minY(), s.maxY(), s.minZ(), s.maxZ());
		}
	}

	/** Block position to {column, row, nearness}. */
	private interface Projection {
		int[] apply(int x, int y, int z);
	}

	private static void view(Graphics2D g, Tree tree, int left, Projection projection, int layers) {
		for (int layer = 0; layer < layers; layer++) {
			int current = layer;
			float light = 0.5F + 0.5F * layer / Math.max(1, layers - 1);     // farther away = darker
			tree.forEach((x, y, z, type) -> {
				int[] p = projection.apply(x, y, z);
				if (p[2] != current) {
					return;
				}
				int r = type == PrimordialAppleTreeShape.WOOD ? 150 : type == PrimordialAppleTreeShape.LEAVES ? 70 : 150;
				int green = type == PrimordialAppleTreeShape.WOOD ? 105 : type == PrimordialAppleTreeShape.LEAVES ? 160 : 210;
				int b = type == PrimordialAppleTreeShape.WOOD ? 60 : type == PrimordialAppleTreeShape.LEAVES ? 55 : 60;
				g.setColor(new Color((int) (r * light), (int) (green * light), (int) (b * light)));
				g.fillRect(left + p[0] * SCALE, TOP + p[1] * SCALE, SCALE, SCALE);
			});
		}
	}
}
