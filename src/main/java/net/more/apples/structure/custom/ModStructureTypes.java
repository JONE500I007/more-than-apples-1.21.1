package net.more.apples.structure.custom;

import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.more.apples.world.mother_tree.MotherTreePiece;
import net.more.apples.world.mother_tree.MotherTreeStructure;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.more.apples.MoreThanApples;

public class ModStructureTypes {
    public static StructureType<ModFixedStructure> FIXED_STRUCTURE;
    /** The Mother of Apple Trees (a giant tree placed as a structure, see MotherTreeStructure). */
    public static StructureType<MotherTreeStructure> MOTHER_TREE;
    public static StructurePieceType MOTHER_TREE_PIECE;

    public static void register() {
        FIXED_STRUCTURE = Registry.register(
                BuiltInRegistries.STRUCTURE_TYPE,
                Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID, "fixed_structure"),
                () -> ModFixedStructure.CODEC
        );
        MOTHER_TREE = Registry.register(
                BuiltInRegistries.STRUCTURE_TYPE,
                Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID, "mother_of_apple_trees"),
                () -> MotherTreeStructure.CODEC
        );
        MOTHER_TREE_PIECE = Registry.register(
                BuiltInRegistries.STRUCTURE_PIECE,
                Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID, "mother_of_apple_trees"),
                (StructurePieceType.ContextlessType) MotherTreePiece::new
        );
    }
}
