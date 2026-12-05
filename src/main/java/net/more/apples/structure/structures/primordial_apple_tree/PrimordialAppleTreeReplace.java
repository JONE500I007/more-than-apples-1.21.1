package net.more.apples.structure.structures.primordial_apple_tree;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/**
 * Which blocks the Primordial Apple Tree may grow into, shared by world generation and the sapling.
 *
 * <p>Small things in the way are replaced, like vanilla trees do: grass, ferns, flowers (also sunflowers and other
 * tall ones, pink petals, wildflowers), vines, leaf litter, dead bushes, snow layers, water and so on, and also
 * dirt and grass blocks (the {@code minecraft:substrate_overworld} tag: dirt, grass block, podzol, mycelium, mud, moss). Lava never.
 */
public final class PrimordialAppleTreeReplace {
	private PrimordialAppleTreeReplace() {
	}

	/** Leaves and wood may go here: air, small plants, snow, and dirt/grass blocks. */
	public static boolean isSoft(BlockState state) {
		if (state.isAir()) {
			return true;
		}
		if (state.getFluidState().is(FluidTags.LAVA)) {
			return false;
		}
		return state.is(BlockTags.REPLACEABLE_BY_TREES)   // vanilla: leaves, small flowers, grass, vines, water ...
				|| state.is(BlockTags.REPLACEABLE)        // snow layers, fire, cave air, ...
				|| state.is(BlockTags.FLOWERS)            // pink petals, wildflowers, other flowers
				|| state.is(BlockTags.SUBSTRATE_OVERWORLD)  // dirt, grass block, podzol, mycelium, mud, moss, ...
				|| state.canBeReplaced();
	}

	/** The vine block for one of the shape's vine types (the side it hangs on). */
	static BlockState vine(byte type) {
		BooleanProperty side = switch (type) {
			case PrimordialAppleTreeShape.VINE_NORTH -> VineBlock.NORTH;
			case PrimordialAppleTreeShape.VINE_SOUTH -> VineBlock.SOUTH;
			case PrimordialAppleTreeShape.VINE_WEST -> VineBlock.WEST;
			default -> VineBlock.EAST;
		};
		return Blocks.VINE.defaultBlockState().setValue(side, true);
	}

	/**
	 * Sets the block. If a two-block-tall plant (tall grass, sunflower, ...) is replaced, its other half is removed
	 * too, so no half plant is left floating.
	 */
	public static void set(LevelAccessor level, BlockPos pos, BlockState current, BlockState newState) {
		if (current.getBlock() instanceof DoublePlantBlock && current.hasProperty(DoublePlantBlock.HALF)) {
			BlockPos other = current.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.LOWER ? pos.above() : pos.below();
			if (level.getBlockState(other).is(current.getBlock())) {
				level.setBlock(other, Blocks.AIR.defaultBlockState(), 2);
			}
		}
		level.setBlock(pos, newState, 2);
	}
}
