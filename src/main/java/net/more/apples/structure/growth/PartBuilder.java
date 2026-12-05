package net.more.apples.structure.growth;

import java.util.Arrays;

/** Collects the blocks of a {@link GrowingTree.Part}. */
public final class PartBuilder {
	private int[] x = new int[256], y = new int[256], z = new int[256];
	private byte[] type = new byte[256];
	private int size;

	public void add(int bx, int by, int bz, byte blockType) {
		if (size == type.length) {
			x = Arrays.copyOf(x, size * 2);
			y = Arrays.copyOf(y, size * 2);
			z = Arrays.copyOf(z, size * 2);
			type = Arrays.copyOf(type, size * 2);
		}
		x[size] = bx;
		y[size] = by;
		z[size] = bz;
		type[size++] = blockType;
	}

	public GrowingTree.Part build() {
		return new GrowingTree.Part(Arrays.copyOf(x, size), Arrays.copyOf(y, size), Arrays.copyOf(z, size),
				Arrays.copyOf(type, size));
	}
}
