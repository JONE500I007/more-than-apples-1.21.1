package net.more.apples.structure.growth;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import net.more.apples.structure.structures.ancient_tree.AncientTreeGrowing;
import net.more.apples.structure.structures.mother_apple_tree.MotherAppleTreeGrowing;
import net.more.apples.structure.structures.primordial_apple_tree.PrimordialAppleTreeGrowing;

/** The trees that grow over time. The name is saved with the world. */
public enum TreeKind {
	MOTHER(new MotherAppleTreeGrowing()),
	PRIMORDIAL(new PrimordialAppleTreeGrowing()),
	ANCIENT(new AncientTreeGrowing()),
	HOLLOW_VEIL(new net.more.apples.structure.structures.hollow_veil_apple_tree.HollowVeilAppleTreeGrowing());

	static final Codec<TreeKind> CODEC = Codec.STRING.comapFlatMap(name -> {
		for (TreeKind kind : values()) {
			if (kind.name().equals(name)) {
				return DataResult.success(kind);
			}
		}
		return DataResult.error(() -> "unknown kind of tree: " + name);
	}, TreeKind::name);

	final GrowingTree tree;

	TreeKind(GrowingTree tree) {
		this.tree = tree;
	}
}
