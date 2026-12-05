import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

import net.more.apples.structure.structures.mother_apple_tree.MotherAppleTreeShape;

/**
 * Draws a Mother Apple Tree from the front, the side and the top.
 * Build first (gradlew compileJava), then: java -cp build/classes/java/main tools/MotherAppleTreePreview.java [seed] [wood]   ("wood" leaves the leaves out)
 * The picture goes to build/tree-preview/mother-SEED.png. The line in the side views is ground level.
 */
public class MotherAppleTreePreview {
	public static void main(String[] args) throws Exception {
		long seed = args.length > 0 ? Long.parseLong(args[0]) : new java.util.Random().nextLong();
		MotherAppleTreeShape tree = MotherAppleTreeShape.of(seed, MotherAppleTreeShape.MAX_HEIGHT);
		boolean woodOnly = args.length > 1 && args[1].equals("wood");
		int reach = MotherAppleTreeShape.MAX_REACH, scale = 2, gap = 30;
		int wide = reach * 2 + 1, tall = tree.maxY() - tree.minY() + 1;
		BufferedImage image = new BufferedImage((wide * 3) * scale + gap * 4, Math.max(tall, wide) * scale + gap * 2,
				BufferedImage.TYPE_INT_RGB);
		Graphics2D g = image.createGraphics();
		g.setColor(new Color(190, 215, 245));
		g.fillRect(0, 0, image.getWidth(), image.getHeight());

		int[][][] nearest = {new int[wide][tall], new int[wide][tall], new int[wide][wide]};
		byte[][][] type = {new byte[wide][tall], new byte[wide][tall], new byte[wide][wide]};
		long[] count = new long[3];
		tree.forEachIn(-reach, -reach, reach, reach, (x, y, z, t) -> {
			count[t == MotherAppleTreeShape.WOOD ? 2 : 1]++;
			if (woodOnly && t != MotherAppleTreeShape.WOOD) {
				return;
			}
			int row = tree.maxY() - y;
			put(nearest[0], type[0], x + reach, row, z + reach + 1, t);
			put(nearest[1], type[1], reach - z, row, x + reach + 1, t);
			put(nearest[2], type[2], x + reach, z + reach, y - tree.minY() + 1, t);
		});
		String[] names = {"FRONT", "SIDE", "TOP"};
		for (int view = 0; view < 3; view++) {
			int left = gap + view * (wide * scale + gap);
			int depths = view == 2 ? tall : wide;
			for (int a = 0; a < wide; a++) {
				for (int b = 0; b < type[view][a].length; b++) {
					if (type[view][a][b] != 0) {
						float light = 0.5F + 0.5F * nearest[view][a][b] / depths;
						boolean wood = type[view][a][b] == MotherAppleTreeShape.WOOD;
						g.setColor(new Color((int) ((wood ? 150 : 70) * light), (int) ((wood ? 105 : 160) * light),
								(int) ((wood ? 60 : 55) * light)));
						g.fillRect(left + a * scale, gap + b * scale, scale, scale);
					}
				}
			}
			g.setColor(Color.BLACK);
			g.drawString(names[view], left, 18);
			if (view < 2) {
				g.fillRect(left, gap + (tree.maxY() + 1) * scale, wide * scale, 1);
			}
		}
		g.drawString("seed " + seed + "   height " + tree.height() + "   trunk " + (int) tree.trunkWidth()
				+ " wide   wood " + count[2] + "   leaves " + count[1], gap, image.getHeight() - 10);
		g.dispose();
		File file = new File("build/tree-preview/mother-" + seed + (woodOnly ? "-wood" : "") + ".png");
		file.getParentFile().mkdirs();
		ImageIO.write(image, "png", file);
		System.out.println(file.getAbsolutePath() + "  height=" + tree.height() + " wood=" + count[2] + " leaves=" + count[1]
				+ " y=" + tree.minY() + ".." + tree.maxY());
	}

	private static void put(int[][] nearest, byte[][] type, int a, int b, int depth, byte t) {
		if (depth > nearest[a][b]) {
			nearest[a][b] = depth;
			type[a][b] = t;
		}
	}
}
