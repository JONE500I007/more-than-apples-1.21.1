package net.more.apples.structure;

import net.minecraft.data.worldgen.BootstrapContext;
import net.more.apples.structure.structures.mother_apple_tree.MotherAppleTreeData;
import net.more.apples.structure.structures.ancient_tree.AncientTreeData;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.more.apples.structure.structures.badlands_hideout.BadlandsHideoutData;
import net.more.apples.structure.structures.primordial_apple_tree.PrimordialAppleTreeData;

/**
 * The list of the mod's structures for datagen. Each structure has its own folder in {@code structures/};
 * to add one, make its folder and call it here.
 */
public class ModStructures {
    public static void bootstrap(BootstrapContext<Structure> context) {
        PrimordialAppleTreeData.bootstrapStructure(context);
        AncientTreeData.bootstrapStructure(context);
        MotherAppleTreeData.bootstrapStructure(context);
        net.more.apples.structure.structures.hollow_veil_apple_tree.HollowVeilAppleTreeData.bootstrapStructure(context);
        BadlandsHideoutData.bootstrapStructure(context);
    }
}
