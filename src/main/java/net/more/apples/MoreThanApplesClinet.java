package net.more.apples;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.fabricmc.fabric.api.event.player.ItemEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.more.apples.block.custom.FoliageTintSource;
import net.more.apples.item.custom.AppleCodexScreen;
import net.more.apples.item.general_item.ModGeneralItems;
import net.more.apples.block.wood_type.ancient_apple.AncientAppleWoodBlocks;
import net.more.apples.block.wood_type.apple_wood.AppleWoodBlocks;
import net.more.apples.block.wood_type.apple_wood.AppleWoodVariants;
import net.more.apples.particle.LeavesTestParticle;
import net.more.apples.particle.ModParticle;

import java.util.List;

public class MoreThanApplesClinet implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // Warn before planting the Mother Apple Sapling. The text is only in the lang files: the lines are
        // tooltip.more-than-apples.mother_apple_sapling.1, .2, .3 ... as many as there are.
        net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback.EVENT.register((stack, context, type, lines) -> {
            if (stack.getItem() == AppleWoodBlocks.MOTHER_APPLE_SAPLING.asItem()) {
                String key = "tooltip.more-than-apples.mother_apple_sapling.";
                for (int line = 1; net.minecraft.locale.Language.getInstance().has(key + line); line++) {
                    lines.add(Component.translatable(key + line)
                            .withStyle(line == 1 ? net.minecraft.ChatFormatting.GOLD : net.minecraft.ChatFormatting.RED));
                }
            }
        });

        BlockColorRegistry.register(List.of(new FoliageTintSource()),
                AppleWoodBlocks.APPLE_LEAVES,
                AppleWoodBlocks.FRUIT_APPLE_LEAVES,
                AppleWoodBlocks.GOLDEN_APPLE_LEAVES,
                AppleWoodBlocks.FRUIT_GOLDEN_APPLE_LEAVES,
                AppleWoodBlocks.MOTHER_APPLE_LEAVES,
                AppleWoodBlocks.PRIMORDIAL_APPLE_LEAVES,
                AppleWoodBlocks.HOLLOW_VEIL_APPLE_LEAVES,

                AncientAppleWoodBlocks.ANCIENT_APPLE_LEAVES,
                AncientAppleWoodBlocks.APPLE_LEAF_LITTER);
        // Signs, boats and shelves of the 4 woods are drawn by JONE500 Wooden API.

        ParticleProviderRegistry.getInstance().register(ModParticle.TEST_LEAVES_PARTICLE, LeavesTestParticle.Factory::new);


        ItemEvents.USE.register((level, player, hand) -> {
            if (level.isClientSide()
                    && player.getItemInHand(hand).getItem() == ModGeneralItems.APPLE_CODEX) {
                Minecraft.getInstance().setScreenAndShow(
                        new AppleCodexScreen(Component.literal("Apple Codex")));
                return InteractionResult.SUCCESS;
            }
            return null;
        });
    }
}
