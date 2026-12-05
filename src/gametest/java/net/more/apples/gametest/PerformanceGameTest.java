package net.more.apples.gametest;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.more.apples.block.custom.AncientAppleLeavesBlock;
import net.more.apples.structure.structures.primordial_apple_tree.PrimordialAppleTreeSaplingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.more.apples.block.wood_type.apple_wood.AppleWoodBlocks;
import net.more.apples.structure.growth.PartBuilder;
import net.more.apples.structure.structures.mother_apple_tree.MotherAppleTreeGrowing;
import net.more.apples.structure.structures.mother_apple_tree.MotherAppleTreeShape;
import net.more.apples.structure.growth.TreeGrowth;
import net.more.apples.structure.growth.TreeKind;
import net.more.apples.structure.structures.mother_apple_tree.MotherAppleTreeSaplingBlock;

/**
 * Runs on a real server without a window ({@code gradlew runGameTest}). Singleplayer runs the same server code inside
 * the game; what this cannot measure is drawing (FPS) and sending blocks to players.
 */
public class PerformanceGameTest {
	private static final List<Long> TICKS = new ArrayList<>();
	private static final List<Long> GAPS = new ArrayList<>(); // start of one tick to the start of the next
	private static long tickStart;
	private static boolean measuring;

	static {
		ServerTickEvents.START_SERVER_TICK.register(server -> {
			long now = System.nanoTime();
			if (measuring && tickStart != 0) {
				GAPS.add(now - tickStart);
			}
			tickStart = now;
		});
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (measuring && tickStart != 0) {
				long busy = System.nanoTime() - tickStart;
				TICKS.add(busy);
				// the test server runs ticks back to back; wait like a real server (20 a second), which also lets
				// chunks that are loading in the background arrive
				long next = tickStart + 50_000_000L;
				server.managedBlock(() -> System.nanoTime() >= next);
			}
		});
	}

	@GameTest
	public void ceilingIsRaised(GameTestHelper helper) {
		for (var key : List.of(Level.OVERWORLD, Level.END)) {
			ServerLevel level = helper.getLevel().getServer().getLevel(key);
			helper.assertTrue(level.getMaxY() == 511, Component.literal(key + " top is " + level.getMaxY()));
		}
		helper.succeed();
	}

	/**
	 * A 48x48x40 piece out of a Mother Apple Tree's crown, placed like the sapling does. Three stages: whole (nothing may
	 * decay), only the thick wood cut (the thin twigs stay), all wood cut (every leaf must decay).
	 */
	@GameTest(maxTicks = 3000, skyAccess = true)
	public void motherLeavesDecay(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos origin = helper.absolutePos(new BlockPos(2, 2, 2)).offset(2000, 80, 0);   // far from the other tests
		long seed = 15;
		MotherAppleTreeShape shape = MotherAppleTreeShape.of(seed, 405);
		int cx = 90, cz = 0, y0 = (int) (shape.height() * 0.7);
		BlockPos base = origin.offset(-cx - 24, -y0, -cz - 24);
		for (int x = -4; x <= 4; x++) {
			for (int z = -4; z <= 4; z++) {
				level.setChunkForced((origin.getX() >> 4) + x, (origin.getZ() >> 4) + z, true);
			}
		}
		List<BlockPos> leaves = new ArrayList<>();
		List<BlockPos> wood = new ArrayList<>();
		MotherAppleTreeGrowing growing = new MotherAppleTreeGrowing();
		PartBuilder builder = new PartBuilder();
		shape.forEachIn(cx - 24, cz - 24, cx + 23, cz + 23, y0, y0 + 39, builder::add);
		var part = builder.build();
		for (int i = 0; i < part.size(); i++) {
			BlockPos p = base.offset(part.x()[i], part.y()[i], part.z()[i]);
			growing.place(level, seed, base, 405, part, i, p);
			(part.type()[i] == MotherAppleTreeShape.WOOD ? wood : leaves).add(p);
		}
		// "thick" wood: surrounded by wood on at least two of the three axes
		List<BlockPos> thick = wood.stream().filter(p -> {
			int axes = 0;
			if (level.getBlockState(p.east()).is(Blocks.OAK_WOOD) && level.getBlockState(p.west()).is(Blocks.OAK_WOOD)) axes++;
			if (level.getBlockState(p.above()).is(Blocks.OAK_WOOD) && level.getBlockState(p.below()).is(Blocks.OAK_WOOD)) axes++;
			if (level.getBlockState(p.north()).is(Blocks.OAK_WOOD) && level.getBlockState(p.south()).is(Blocks.OAK_WOOD)) axes++;
			return axes >= 2;
		}).toList();
		System.out.println("PERF mother decay: " + leaves.size() + " leaves, " + wood.size() + " wood, " + thick.size() + " thick");
		// The piece is cut out of a tree: leaves at its faces count their steps to wood that isn't here. Let every leaf
		// work out its distance again first (in a whole tree they are right already); the ones still alive are the baseline.
		for (BlockPos p : leaves) {
			level.scheduleTick(p, AppleWoodBlocks.MOTHER_APPLE_LEAVES, 1);
		}
		helper.runAfterDelay(300, () -> {
		List<BlockPos> baseline = leaves.stream().filter(p -> motherDead(level, List.of(p)) == 0).toList();
		System.out.println("PERF mother decay: alive with the piece whole " + baseline.size() + " of " + leaves.size());
		for (BlockPos p : thick) {
			level.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
		}
		helper.runAfterDelay(300, () -> {
			System.out.println("PERF mother decay, thick wood cut: leaves decayed or marked "
					+ motherDead(level, baseline) + " of " + baseline.size());
			for (BlockPos p : wood) {
				level.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
			}
			helper.runAfterDelay(900, () -> {
				long dead = motherDead(level, baseline);
				System.out.println("PERF mother decay, all wood cut: leaves decayed or marked " + dead + " of " + baseline.size());
				for (int x = -4; x <= 4; x++) {
					for (int z = -4; z <= 4; z++) {
						level.setChunkForced((origin.getX() >> 4) + x, (origin.getZ() >> 4) + z, false);
					}
				}
				helper.assertTrue(dead > baseline.size() * 99L / 100, Component.literal((baseline.size() - dead) + " leaves stayed"));
				helper.succeed();
			});
		});
		});
	}

	private static long motherDead(ServerLevel level, List<BlockPos> leaves) {
		return leaves.stream().map(level::getBlockState).filter(state -> !state.is(AppleWoodBlocks.MOTHER_APPLE_LEAVES)
				|| state.getValue(AncientAppleLeavesBlock.DISTANCE) == AncientAppleLeavesBlock.DECAY_DISTANCE).count();
	}

	/** Planted on one block high in the air (like in a void world): the trunk must show soon. */
	@GameTest(maxTicks = 3000, skyAccess = true)
	public void motherTreeInTheVoid(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos pos = helper.absolutePos(new BlockPos(2, 2, 2)).offset(0, 100, -3000);
		level.setBlock(pos.below(), Blocks.DIRT.defaultBlockState(), 2);
		level.setBlock(pos, AppleWoodBlocks.MOTHER_APPLE_SAPLING.defaultBlockState(), 2);
		MotherAppleTreeSaplingBlock sapling = (MotherAppleTreeSaplingBlock) AppleWoodBlocks.MOTHER_APPLE_SAPLING;
		for (int step = 0; step < 2; step++) {
			sapling.advanceTree(level, pos, level.getBlockState(pos), level.getRandom());
		}
		long start = level.getGameTime();
		boolean[] seen = {false};
		helper.succeedWhen(() -> {
			if (!seen[0] && level.getBlockState(pos.above(5)).is(Blocks.OAK_WOOD)) {
				seen[0] = true;
				System.out.println("PERF void: trunk visible after " + (level.getGameTime() - start) + " ticks");
				// only one tree of a kind grows at a time: left growing, it would slow down the growth measurement
				TreeGrowth.stopForTest(level, pos);
			}
			helper.assertTrue(seen[0], Component.literal("no trunk yet"));
		});
	}

	/** Closing and opening the world while a tree grows: it must end up the same as one grown in one go. */
	@GameTest(maxTicks = 2000, skyAccess = true)
	public void treeGrowsOnAfterReload(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos a = helper.absolutePos(new BlockPos(2, 2, 2)).offset(0, 60, 3000);
		BlockPos b = a.offset(600, 0, 0);
		for (BlockPos p : List.of(a, b)) {
			for (int x = -3; x <= 3; x++) {
				for (int z = -3; z <= 3; z++) {
					level.setChunkForced((p.getX() >> 4) + x, (p.getZ() >> 4) + z, true);
				}
			}
		}
		TreeGrowth.start(level, TreeKind.ANCIENT, a, 99L, 0);
		helper.runAfterDelay(200, () -> {
			helper.assertTrue(!TreeGrowth.isGrowing(level, TreeKind.ANCIENT), Component.literal("first tree not finished"));
			TreeGrowth.start(level, TreeKind.ANCIENT, b, 99L, 0);
			helper.runAfterDelay(10, () -> {
				helper.assertTrue(TreeGrowth.isGrowing(level, TreeKind.ANCIENT), Component.literal("finished too soon to test"));
				TreeGrowth.reloadForTest(level);
				helper.assertTrue(TreeGrowth.isGrowing(level, TreeKind.ANCIENT), Component.literal("the tree was lost on reload"));
				helper.runAfterDelay(200, () -> {
					int blocks = 0, different = 0;
					for (BlockPos p : BlockPos.betweenClosed(-40, 0, -40, 40, 55, 40)) {
						var first = level.getBlockState(a.offset(p)).getBlock();
						if (first != Blocks.AIR) {
							blocks++;
						}
						if (first != level.getBlockState(b.offset(p)).getBlock()) {
							different++;
						}
					}
					System.out.println("PERF reload: " + blocks + " blocks, different after reload: " + different);
					for (BlockPos p : List.of(a, b)) {
						for (int x = -3; x <= 3; x++) {
							for (int z = -3; z <= 3; z++) {
								level.setChunkForced((p.getX() >> 4) + x, (p.getZ() >> 4) + z, false);
							}
						}
					}
					helper.assertTrue(blocks > 5000 && different == 0, Component.literal(different + " blocks differ of " + blocks));
					helper.succeed();
				});
			});
		});
	}

	/** Primordial tree: no leaf may decay while the tree stands; once the wood is gone they all must. */
	@GameTest(maxTicks = 2000, skyAccess = true)
	public void leavesDecayOnlyWhenWoodIsGone(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos pos = helper.absolutePos(new BlockPos(2, 2, 2)).offset(-2000, 60, 0);   // far from the Mother Apple Tree growing
		// as if a player stood here: scheduled and random ticks only run in chunks that are ticking
		for (int x = -3; x <= 3; x++) {
			for (int z = -3; z <= 3; z++) {
				level.setChunkForced((pos.getX() >> 4) + x, (pos.getZ() >> 4) + z, true);
			}
		}
		level.setBlock(pos.below(), Blocks.DIRT.defaultBlockState(), 2);
		level.setBlock(pos, AppleWoodBlocks.PRIMORDIAL_APPLE_SAPLING.defaultBlockState(), 2);
		PrimordialAppleTreeSaplingBlock sapling = (PrimordialAppleTreeSaplingBlock) AppleWoodBlocks.PRIMORDIAL_APPLE_SAPLING;
		for (int step = 0; step < 2; step++) {
			sapling.advanceTree(level, pos, level.getBlockState(pos), level.getRandom());
		}
		long startTick = level.getGameTime();
		helper.assertTrue(TreeGrowth.isGrowing(level, TreeKind.PRIMORDIAL), Component.literal("the sapling did not start"));
		helper.runAfterDelay(150, () -> checkDecay(helper, level, pos, startTick));
	}

	private static void checkDecay(GameTestHelper helper, ServerLevel level, BlockPos pos, long startTick) {
		helper.assertTrue(!TreeGrowth.isGrowing(level, TreeKind.PRIMORDIAL), Component.literal("still growing after 150 ticks"));
		List<BlockPos> leaves = new ArrayList<>();
		List<BlockPos> wood = new ArrayList<>();
		for (BlockPos p : BlockPos.betweenClosed(pos.offset(-40, -15, -40), pos.offset(40, 100, 40))) {
			BlockState state = level.getBlockState(p);
			if (state.is(AppleWoodBlocks.PRIMORDIAL_APPLE_LEAVES)) {
				leaves.add(p.immutable());
			} else if (state.is(Blocks.OAK_WOOD)) {
				wood.add(p.immutable());
			}
		}
		helper.assertTrue(leaves.size() > 1000, Component.literal("no tree grew: " + leaves.size() + " leaves"));
		// touch every leaf, as a player breaking blocks nearby would: each works out its distance again
		for (BlockPos p : leaves) {
			level.scheduleTick(p, AppleWoodBlocks.PRIMORDIAL_APPLE_LEAVES, 1);
		}
		helper.runAfterDelay(100, () -> {
			long dying = count(level, leaves, true);
			System.out.println("PERF decay: " + leaves.size() + " leaves, would decay with the tree whole: " + dying);
			helper.assertTrue(dying < leaves.size() / 100, Component.literal(dying + " leaves would decay on a whole tree"));
			for (BlockPos p : wood) {
				level.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
			}
			helper.runAfterDelay(600, () -> {
				long left = leaves.size() - count(level, leaves, false) - count(level, leaves, true);
				long marked = count(level, leaves, true);
				long gone = count(level, leaves, false);
				System.out.println("PERF decay after cutting, 30 s: gone " + gone + ", about to decay " + marked + ", still alive " + left);
				helper.assertTrue(left < leaves.size() / 100, Component.literal(left + " leaves stayed alive without wood"));
				for (int x = -3; x <= 3; x++) {
					for (int z = -3; z <= 3; z++) {
						level.setChunkForced((pos.getX() >> 4) + x, (pos.getZ() >> 4) + z, false);
					}
				}
				helper.succeed();
			});
		});
	}

	/** Leaves that are marked to decay ({@code marked}), or already gone. */
	private static long count(ServerLevel level, List<BlockPos> leaves, boolean marked) {
		return leaves.stream().map(level::getBlockState).filter(state -> {
			boolean isLeaf = state.is(AppleWoodBlocks.PRIMORDIAL_APPLE_LEAVES);
			return marked ? isLeaf && state.getValue(AncientAppleLeavesBlock.DISTANCE) == AncientAppleLeavesBlock.DECAY_DISTANCE : !isLeaf;
		}).count();
	}

	/** Hollow Veil tree: grows from its sapling, no leaf may decay while it stands; once the wood is gone they all must. */
	@GameTest(maxTicks = 3000, skyAccess = true)
	public void hollowVeilGrowsAndDecays(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos pos = helper.absolutePos(new BlockPos(2, 2, 2)).offset(-2000, 60, 2000);   // far from the other tests
		for (int x = -3; x <= 3; x++) {
			for (int z = -3; z <= 3; z++) {
				level.setChunkForced((pos.getX() >> 4) + x, (pos.getZ() >> 4) + z, true);
			}
		}
		level.setBlock(pos.below(), Blocks.DIRT.defaultBlockState(), 2);
		level.setBlock(pos, AppleWoodBlocks.HOLLOW_VEIL_APPLE_SAPLING.defaultBlockState(), 2);
		var sapling = (net.more.apples.structure.structures.hollow_veil_apple_tree.HollowVeilAppleTreeSaplingBlock)
				AppleWoodBlocks.HOLLOW_VEIL_APPLE_SAPLING;
		for (int step = 0; step < 2; step++) {
			sapling.advanceTree(level, pos, level.getBlockState(pos), level.getRandom());
		}
		helper.assertTrue(TreeGrowth.isGrowing(level, TreeKind.HOLLOW_VEIL), Component.literal("the sapling did not start"));
		helper.runAfterDelay(300, () -> {
			helper.assertTrue(!TreeGrowth.isGrowing(level, TreeKind.HOLLOW_VEIL), Component.literal("still growing"));
			List<BlockPos> leaves = new ArrayList<>();
			List<BlockPos> wood = new ArrayList<>();
			for (BlockPos p : BlockPos.betweenClosed(pos.offset(-46, 0, -46), pos.offset(46, 80, 46))) {
				BlockState state = level.getBlockState(p);
				if (state.is(AppleWoodBlocks.HOLLOW_VEIL_APPLE_LEAVES)) {
					leaves.add(p.immutable());
				} else if (state.is(Blocks.OAK_WOOD)) {
					wood.add(p.immutable());
				}
			}
			helper.assertTrue(leaves.size() > 300 && wood.size() > 1000,
					Component.literal("no tree grew: " + leaves.size() + " leaves, " + wood.size() + " wood"));
			for (BlockPos p : leaves) {
				level.scheduleTick(p, AppleWoodBlocks.HOLLOW_VEIL_APPLE_LEAVES, 1);
			}
			helper.runAfterDelay(100, () -> {
				long dying = hollowDead(level, leaves);
				System.out.println("PERF hollow: " + wood.size() + " wood, " + leaves.size() + " leaves, would decay whole: " + dying);
				helper.assertTrue(dying == 0, Component.literal(dying + " leaves would decay on a whole tree"));
				for (BlockPos p : wood) {
					level.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
				}
				helper.runAfterDelay(900, () -> {
					long dead = hollowDead(level, leaves);
					System.out.println("PERF hollow, wood cut: decayed or marked " + dead + " of " + leaves.size());
					helper.assertTrue(dead > leaves.size() * 99L / 100, Component.literal((leaves.size() - dead) + " leaves stayed"));
					for (int x = -3; x <= 3; x++) {
						for (int z = -3; z <= 3; z++) {
							level.setChunkForced((pos.getX() >> 4) + x, (pos.getZ() >> 4) + z, false);
						}
					}
					helper.succeed();
				});
			});
		});
	}

	private static long hollowDead(ServerLevel level, List<BlockPos> leaves) {
		return leaves.stream().map(level::getBlockState).filter(state -> !state.is(AppleWoodBlocks.HOLLOW_VEIL_APPLE_LEAVES)
				|| state.getValue(AncientAppleLeavesBlock.DISTANCE) == AncientAppleLeavesBlock.DECAY_DISTANCE).count();
	}

	/** Plants a Mother Apple Tree like a player with bone meal would, and records every server tick until it is grown. */
	@GameTest(maxTicks = 40000, skyAccess = true) // skyAccess: no barrier ceiling over the sapling
	public void motherTreeGrowth(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos pos = helper.absolutePos(new BlockPos(2, 2, 2));
		MotherAppleTreeSaplingBlock sapling = (MotherAppleTreeSaplingBlock) AppleWoodBlocks.MOTHER_APPLE_SAPLING;
		boolean[] planted = {false};
		long[] started = {0};

		helper.succeedWhen(() -> {
			if (!planted[0]) {
				// only one tree of a kind grows at a time: another test's tree would be counted into this measurement.
				// The first ticks are left for the other tests to plant theirs.
				helper.assertTrue(helper.getTick() > 5 && !TreeGrowth.isGrowing(level, TreeKind.MOTHER),
						Component.literal("waiting for another Mother Apple Tree"));
				level.setBlock(pos, AppleWoodBlocks.MOTHER_APPLE_SAPLING.defaultBlockState(), 2);
				for (int step = 0; step < 2; step++) {
					sapling.advanceTree(level, pos, level.getBlockState(pos), level.getRandom());
				}
				helper.assertTrue(TreeGrowth.isGrowing(level, TreeKind.MOTHER), Component.literal("the sapling did not start a tree"));
				planted[0] = true;
				TICKS.clear();
				GAPS.clear();
				measuring = true;
				started[0] = System.nanoTime();
			}
			helper.assertTrue(!TreeGrowth.isGrowing(level, TreeKind.MOTHER), Component.literal("still growing"));
			if (!measuring) {
				return;
			}
			measuring = false;
			List<Long> sorted = new ArrayList<>(TICKS);
			Collections.sort(sorted);
			int n = sorted.size();
			double average = sorted.stream().mapToLong(Long::longValue).average().orElse(0) / 1e6;
			long slow = sorted.stream().filter(t -> t > 50_000_000L).count();
			System.out.printf("PERF growth: planted at y %d, %d ticks, %.1f s of work; tick ms: average %.1f, middle %.1f, "
							+ "95%% %.1f, worst %.1f; ticks over 50 ms: %d%n",
					pos.getY(), n, (System.nanoTime() - started[0]) / 1e9, average, sorted.get(n / 2) / 1e6,
					sorted.get(n * 95 / 100) / 1e6, sorted.get(n - 1) / 1e6, slow);
			List<Long> gaps = new ArrayList<>(GAPS.subList(Math.min(1, GAPS.size()), GAPS.size()));
			Collections.sort(gaps);
			System.out.printf("PERF tick to tick (50 ms = keeping up): middle %.1f, 95%% %.1f, worst %.1f; over 60 ms: %d%n",
					gaps.get(gaps.size() / 2) / 1e6, gaps.get(gaps.size() * 95 / 100) / 1e6, gaps.get(gaps.size() - 1) / 1e6,
					gaps.stream().filter(g -> g > 60_000_000L).count());
			Runtime runtime = Runtime.getRuntime();
			System.out.printf("PERF memory: %d MB used of %d MB allowed%n",
					(runtime.totalMemory() - runtime.freeMemory()) >> 20, runtime.maxMemory() >> 20);
		});
	}
}
