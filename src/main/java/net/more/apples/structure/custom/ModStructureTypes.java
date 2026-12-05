package net.more.apples.structure.custom;

import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.more.apples.structure.structures.ancient_tree.AncientTreePiece;
import net.more.apples.structure.structures.ancient_tree.AncientTreeStructure;
import net.more.apples.structure.structures.primordial_apple_tree.PrimordialAppleTreePiece;
import net.more.apples.structure.structures.primordial_apple_tree.PrimordialAppleTreeStructure;

import net.more.apples.structure.structures.mother_apple_tree.MotherAppleTreePiece;
import net.more.apples.structure.structures.mother_apple_tree.MotherAppleTreeStructure;
import net.more.apples.structure.structures.hollow_veil_apple_tree.HollowVeilAppleTreePiece;
import net.more.apples.structure.structures.hollow_veil_apple_tree.HollowVeilAppleTreeStructure;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.more.apples.MoreThanApples;

public class ModStructureTypes {
    public static StructureType<ModFixedStructure> FIXED_STRUCTURE;
    /** The Primordial Apple Tree (a giant tree placed as a structure, see PrimordialAppleTreeStructure). */
    public static StructureType<PrimordialAppleTreeStructure> PRIMORDIAL_APPLE_TREE;
    public static StructurePieceType PRIMORDIAL_APPLE_TREE_PIECE;
    public static StructureType<AncientTreeStructure> ANCIENT_TREE;
    public static StructurePieceType ANCIENT_TREE_PIECE;
    public static StructureType<MotherAppleTreeStructure> MOTHER_APPLE_TREE;
    public static StructurePieceType MOTHER_APPLE_TREE_PIECE;

    public static StructureType<HollowVeilAppleTreeStructure> HOLLOW_VEIL_APPLE_TREE;
    public static StructurePieceType HOLLOW_VEIL_APPLE_TREE_PIECE;

    public static void register() {
        FIXED_STRUCTURE = Registry.register(
                BuiltInRegistries.STRUCTURE_TYPE,
                Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID, "fixed_structure"),
                () -> ModFixedStructure.CODEC
        );
        PRIMORDIAL_APPLE_TREE = Registry.register(
                BuiltInRegistries.STRUCTURE_TYPE,
                Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID, "primordial_apple_tree"),
                () -> PrimordialAppleTreeStructure.CODEC
        );
        PRIMORDIAL_APPLE_TREE_PIECE = Registry.register(
                BuiltInRegistries.STRUCTURE_PIECE,
                Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID, "primordial_apple_tree"),
                (StructurePieceType.ContextlessType) PrimordialAppleTreePiece::new
        );
        ANCIENT_TREE = Registry.register(
                BuiltInRegistries.STRUCTURE_TYPE,
                Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID, "ancient_apple_tree"),
                () -> AncientTreeStructure.CODEC
        );
        ANCIENT_TREE_PIECE = Registry.register(
                BuiltInRegistries.STRUCTURE_PIECE,
                Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID, "ancient_apple_tree"),
                (StructurePieceType.ContextlessType) AncientTreePiece::new
        );
        MOTHER_APPLE_TREE = Registry.register(
                BuiltInRegistries.STRUCTURE_TYPE,
                Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID, "mother_apple_tree"),
                () -> MotherAppleTreeStructure.CODEC
        );
        MOTHER_APPLE_TREE_PIECE = Registry.register(
                BuiltInRegistries.STRUCTURE_PIECE,
                Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID, "mother_apple_tree"),
                (StructurePieceType.ContextlessType) MotherAppleTreePiece::new
        );
        HOLLOW_VEIL_APPLE_TREE = Registry.register(
                BuiltInRegistries.STRUCTURE_TYPE,
                Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID, "hollow_veil_apple_tree"),
                () -> HollowVeilAppleTreeStructure.CODEC
        );
        HOLLOW_VEIL_APPLE_TREE_PIECE = Registry.register(
                BuiltInRegistries.STRUCTURE_PIECE,
                Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID, "hollow_veil_apple_tree"),
                (StructurePieceType.ContextlessType) HollowVeilAppleTreePiece::new
        );
    }
}
