package net.more.apples.datagen.model.all_apple;

import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.data.models.model.TexturedModel;
import net.more.apples.block.general_block.ModGeneralBlock;
import net.more.apples.block.wood_type.ancient_apple.AncientAppleWoodBlocks;
import net.more.apples.block.wood_type.apple_wood.AppleWoodBlocks;
import net.more.apples.block.wood_type.apple_wood.AppleWoodVariants;
import net.more.apples.datagen.provider.ModModelProvider;
import net.more.apples.datagen.recipe.AppleRecipes;
import net.more.apples.item.apple_wood_item.AppleWoodItem;

public final class AppleModels {
    /** Placeholder texture for the Primordial Apple Sapling until it has its own. */
    private static final Material OAK_SAPLING_TEXTURE = new Material(Identifier.withDefaultNamespace("block/oak_sapling"));

    private AppleModels() {
    }

    public static void addBlockModels(BlockModelGenerators generators) {

        // --- Apple Wood Family ---
//        BlockModelGenerators.BlockFamilyProvider family =
//                generators.family(AppleWoodBlocks.APPLE_PLANKS);
        generators.family(AppleWoodBlocks.APPLE_PLANKS)
                .generateFor(AppleRecipes.APPLE_WOOD_FAMILY);

//        family.stairs(AppleWoodVariants.APPLE_STAIRS);
//        family.slab(AppleWoodVariants.APPLE_SLAB);
//
//        family.button(AppleWoodVariants.APPLE_BUTTON);
//        family.pressurePlate(AppleWoodVariants.APPLE_PRESSURE_PLATE);
//
//        family.fence(AppleWoodVariants.APPLE_FENCE);
//        family.fenceGate(AppleWoodVariants.APPLE_FENCE_GATE);

        // --- Apple Door & Trapdoor ---
//        generators.createDoor(AppleWoodVariants.APPLE_DOOR);
//        generators.createTrapdoor(AppleWoodVariants.APPLE_TRAPDOOR);

        // --- Apple Signs ---
//        generators.createParticleOnlyBlock(
//                AppleWoodVariants.APPLE_STANDING_SIGN,
//                AppleWoodBlocks.APPLE_PLANKS
//        );
//
//        generators.createParticleOnlyBlock(
//                AppleWoodVariants.APPLE_WALL_SIGN,
//                AppleWoodBlocks.APPLE_PLANKS
//        );

        // --- Apple Hanging Signs ---
//        generators.createHangingSign(
//                AppleWoodBlocks.STRIPPED_APPLE_LOG,
//                AppleWoodVariants.APPLE_HANGING_SIGN_BLOCK,
//                AppleWoodVariants.APPLE_WALL_HANGING_SIGN
//        );


//        generators.family(AppleWoodBlocks.APPLE_PLANKS)
//                .generateFor(AppleRecipes.APPLE_WOOD_FAMILY);

        // --- Apple Logs ---
        generators.woodProvider(AppleWoodBlocks.APPLE_LOG)
                .log(AppleWoodBlocks.APPLE_LOG)
                .wood(AppleWoodBlocks.APPLE_WOOD);

        generators.woodProvider(AppleWoodBlocks.STRIPPED_APPLE_LOG)
                .log(AppleWoodBlocks.STRIPPED_APPLE_LOG)
                .wood(AppleWoodBlocks.STRIPPED_APPLE_WOOD);

        // --- Apple Shelf ---
        generators.createShelf(
                AppleWoodVariants.APPLE_SHELF,
                AppleWoodBlocks.STRIPPED_APPLE_LOG
        );

        // --- Apple Sapling ---
        generators.createCrossBlock(
                AppleWoodBlocks.APPLE_SAPLING,
                BlockModelGenerators.PlantType.NOT_TINTED
        );
        generators.createCrossBlock(
                AppleWoodBlocks.GOLDEN_APPLE_SAPLING,
                BlockModelGenerators.PlantType.NOT_TINTED
        );
        // Primordial Apple Sapling: uses vanilla's oak sapling texture for now
        generators.createCrossBlock(
                AppleWoodBlocks.PRIMORDIAL_APPLE_SAPLING,
                BlockModelGenerators.PlantType.NOT_TINTED,
                TextureMapping.cross(OAK_SAPLING_TEXTURE)
        );

        // Mother Apple Tree: vanilla oak textures for now
        generators.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(AppleWoodBlocks.MOTHER_APPLE_LEAVES,
                BlockModelGenerators.plainVariant(Identifier.withDefaultNamespace("block/oak_leaves"))));
        generators.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(AppleWoodBlocks.PRIMORDIAL_APPLE_LEAVES,
                BlockModelGenerators.plainVariant(Identifier.withDefaultNamespace("block/oak_leaves"))));
        generators.createCrossBlock(
                AppleWoodBlocks.MOTHER_APPLE_SAPLING,
                BlockModelGenerators.PlantType.NOT_TINTED,
                TextureMapping.cross(OAK_SAPLING_TEXTURE)
        );

        // Hollow Veil Apple Tree: vanilla oak textures for now
        generators.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(AppleWoodBlocks.HOLLOW_VEIL_APPLE_LEAVES,
                BlockModelGenerators.plainVariant(Identifier.withDefaultNamespace("block/oak_leaves"))));
        generators.createCrossBlock(
                AppleWoodBlocks.HOLLOW_VEIL_APPLE_SAPLING,
                BlockModelGenerators.PlantType.NOT_TINTED,
                TextureMapping.cross(OAK_SAPLING_TEXTURE)
        );

        generators.createTrivialBlock(ModGeneralBlock.APPLE_BARREL,
                TexturedModel.CUBE_BOTTOM_TOP.updateTexture((map) -> {
                    map.put(TextureSlot.TOP, TextureMapping.getBlockTexture(ModGeneralBlock.APPLE_BARREL, "_top"));
                    map.put(TextureSlot.BOTTOM, TextureMapping.getBlockTexture(ModGeneralBlock.APPLE_BARREL, "_bottom"));
                    map.put(TextureSlot.SIDE, TextureMapping.getBlockTexture(ModGeneralBlock.APPLE_BARREL, ""));
                }));
    }

    public static void addItemModels(ItemModelGenerators generators) {

        // --- Apple Sapling ---
        ModModelProvider.flatItem(
                generators,
                AppleWoodBlocks.APPLE_SAPLING.asItem(),
                ModelTemplates.FLAT_ITEM
        );
        ModModelProvider.flatItem(
                generators,
                AppleWoodBlocks.GOLDEN_APPLE_SAPLING.asItem(),
                ModelTemplates.FLAT_ITEM
        );
        // Primordial Apple Sapling: flat item with vanilla's oak sapling texture for now
        Item primordialSapling = AppleWoodBlocks.PRIMORDIAL_APPLE_SAPLING.asItem();
        generators.itemModelOutput.accept(primordialSapling, ItemModelUtils.plainModel(ModelTemplates.FLAT_ITEM.create(
                ModelLocationUtils.getModelLocation(primordialSapling), TextureMapping.layer0(OAK_SAPLING_TEXTURE), generators.modelOutput)));

        generators.itemModelOutput.accept(AppleWoodBlocks.MOTHER_APPLE_LEAVES.asItem(), ItemModelUtils.tintedModel(
                Identifier.withDefaultNamespace("block/oak_leaves"), ItemModelUtils.constantTint(0xFF48B518)));
        generators.itemModelOutput.accept(AppleWoodBlocks.PRIMORDIAL_APPLE_LEAVES.asItem(), ItemModelUtils.tintedModel(
                Identifier.withDefaultNamespace("block/oak_leaves"), ItemModelUtils.constantTint(0xFF48B518)));
        generators.itemModelOutput.accept(AppleWoodBlocks.HOLLOW_VEIL_APPLE_LEAVES.asItem(), ItemModelUtils.tintedModel(
                Identifier.withDefaultNamespace("block/oak_leaves"), ItemModelUtils.constantTint(0xFF48B518)));
        Item veilSapling = AppleWoodBlocks.HOLLOW_VEIL_APPLE_SAPLING.asItem();
        generators.itemModelOutput.accept(veilSapling, ItemModelUtils.plainModel(ModelTemplates.FLAT_ITEM.create(
                ModelLocationUtils.getModelLocation(veilSapling), TextureMapping.layer0(OAK_SAPLING_TEXTURE), generators.modelOutput)));
        Item motherSapling = AppleWoodBlocks.MOTHER_APPLE_SAPLING.asItem();
        generators.itemModelOutput.accept(motherSapling, ItemModelUtils.plainModel(ModelTemplates.FLAT_ITEM.create(
                ModelLocationUtils.getModelLocation(motherSapling), TextureMapping.layer0(OAK_SAPLING_TEXTURE), generators.modelOutput)));

        // --- Apple Sign ---
//        ModModelProvider.flatItem(
//                generators,
//                AppleWoodItem.APPLE_SIGN,
//                ModelTemplates.FLAT_ITEM
//        );

        // --- Apple Boats ---
        ModModelProvider.flatItem(
                generators,
                AppleWoodItem.APPLE_BOAT,
                ModelTemplates.FLAT_ITEM
        );

        ModModelProvider.flatItem(
                generators,
                AppleWoodItem.APPLE_CHEST_BOAT,
                ModelTemplates.FLAT_ITEM
        );
    }
}
