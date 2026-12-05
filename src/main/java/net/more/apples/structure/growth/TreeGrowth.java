package net.more.apples.structure.growth;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.mojang.serialization.Codec;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.more.apples.MoreThanApples;

/**
 * Grows planted trees a few blocks each tick (see {@link GrowingTree#blocksPerTick}), so that growing causes no lag.
 * Trees still growing are saved with the world.
 *
 * <p>One tree of each kind grows at a time; a second one of the same kind waits for the first.
 * A tick never waits for a chunk: if one isn't loaded it is asked for and loads in the background.
 */
public class TreeGrowth extends SavedData {
	/** @param part the part being placed, @param next the next block in it */
	private record Job(TreeKind kind, long seed, BlockPos base, int heightLimit, int part, int next) {
		static final Codec<Job> CODEC = RecordCodecBuilder.create(i -> i.group(
				TreeKind.CODEC.fieldOf("tree").forGetter(Job::kind),
				Codec.LONG.fieldOf("seed").forGetter(Job::seed),
				BlockPos.CODEC.fieldOf("base").forGetter(Job::base),
				Codec.INT.fieldOf("height_limit").forGetter(Job::heightLimit),
				Codec.INT.fieldOf("part").forGetter(Job::part),
				Codec.INT.fieldOf("next").forGetter(Job::next)
		).apply(i, Job::new));
	}

	/** Each job is read on its own: one that can't be read (say a kind of tree that no longer exists) is dropped alone. */
	private static final Codec<TreeGrowth> CODEC = Codec.PASSTHROUGH.listOf().xmap(
			saved -> new TreeGrowth(saved.stream().flatMap(entry -> Job.CODEC.parse(entry)
					.resultOrPartial(error -> MoreThanApples.LOGGER.warn("Dropped a growing tree: {}", error)).stream()).toList()),
			data -> data.jobs.stream().map(job -> new Dynamic<>(NbtOps.INSTANCE,
					Job.CODEC.encodeStart(NbtOps.INSTANCE, job).getOrThrow())).<Dynamic<?>>map(d -> d).toList()
	).fieldOf("jobs").codec();

	private static final SavedDataType<TreeGrowth> TYPE = new SavedDataType<>(
			Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID, "tree_growth"),
			TreeGrowth::new, CODEC, DataFixTypes.SAVED_DATA_COMMAND_STORAGE);

	/** Keeps a chunk loaded for 30 s (a growing tree comes back to it layer after layer); not saved with the world. */
	private static final TicketType TICKET = Registry.register(BuiltInRegistries.TICKET_TYPE,
			Identifier.fromNamespaceAndPath(MoreThanApples.MOD_ID, "tree_growth"),
			new TicketType(600L, TicketType.FLAG_LOADING | TicketType.FLAG_KEEP_DIMENSION_ACTIVE));

	/** Also stop for this tick after so much time (parts without blocks cost time but no blocks). */
	private static final long NANOS_PER_TICK = 20_000_000L;
	/** How many chunks are asked for in advance, and how many parts ahead are looked through to find them. */
	private static final int AHEAD = 24, LOOK_AHEAD = 600;

	private final List<Job> jobs;
	/** The part each kind of tree is placing now (worked out again after loading a world). */
	private final Map<TreeKind, Cached> cache = new HashMap<>();

	private record Cached(long seed, BlockPos base, int index, GrowingTree.Part part) {
	}

	private TreeGrowth() {
		this(List.of());
	}

	private TreeGrowth(List<Job> jobs) {
		this.jobs = new ArrayList<>(jobs);
	}

	public static void register() {
		ServerTickEvents.END_LEVEL_TICK.register(level -> {
			TreeGrowth data = level.getDataStorage().get(TYPE);
			if (data != null && !data.jobs.isEmpty()) {
				data.tick(level);
			}
		});
	}

	/** Players this near hear that a tree has to wait. */
	private static final int TELL_WITHIN = 128;

	/** Grows a tree where {@code base} is. If one of its kind is still growing, it waits and players nearby are told. */
	public static void start(ServerLevel level, TreeKind kind, BlockPos base, long seed, int heightLimit) {
		TreeGrowth data = level.getDataStorage().computeIfAbsent(TYPE);
		if (isGrowing(level, kind)) {
			for (ServerPlayer player : level.players()) {
				if (player.blockPosition().closerThan(base, TELL_WITHIN)) {
					player.sendSystemMessage(Component.translatable("message.more-than-apples.tree_waiting")
							.withStyle(ChatFormatting.GOLD));
				}
			}
		}
		data.jobs.add(new Job(kind, seed, base.immutable(), heightLimit, 0, 0));
		data.setDirty();
	}

	/** Whether a tree of this kind is still growing in this world. */
	public static boolean isGrowing(ServerLevel level, TreeKind kind) {
		TreeGrowth data = level.getDataStorage().get(TYPE);
		return data != null && data.jobs.stream().anyMatch(job -> job.kind == kind);
	}

	/** For the tests: stops the trees growing at {@code base}, so none is saved with the world for the next run. */
	public static void stopForTest(ServerLevel level, BlockPos base) {
		TreeGrowth data = level.getDataStorage().computeIfAbsent(TYPE);
		for (Job job : data.jobs) {
			if (job.base.equals(base)) {
				job.kind.tree.finished(job.seed, job.heightLimit);
			}
		}
		data.jobs.removeIf(job -> job.base.equals(base));
		data.cache.clear();
		data.setDirty();
	}

	/** For the tests: saves the growing trees and reads them back, like closing and opening the world. */
	public static void reloadForTest(ServerLevel level) {
		TreeGrowth data = level.getDataStorage().computeIfAbsent(TYPE);
		Tag saved = CODEC.encodeStart(NbtOps.INSTANCE, data).getOrThrow();
		TreeGrowth loaded = CODEC.parse(NbtOps.INSTANCE, saved).getOrThrow();
		loaded.setDirty();
		level.getDataStorage().set(TYPE, loaded);
	}

	private void tick(ServerLevel level) {
		Set<TreeKind> seen = new HashSet<>();
		for (int i = 0; i < jobs.size(); i++) {
			if (!seen.add(jobs.get(i).kind)) {
				continue;                                    // waits for the one before it
			}
			Job after = grow(level, jobs.get(i));
			if (after == null) {
				cache.remove(jobs.get(i).kind);
				jobs.get(i).kind.tree.finished(jobs.get(i).seed, jobs.get(i).heightLimit);
				jobs.remove(i--);
			} else {
				jobs.set(i, after);
			}
			setDirty();
		}
	}

	/** Places this tick's blocks of one tree. Returns where to go on, or null when the tree is finished. */
	private Job grow(ServerLevel level, Job job) {
		GrowingTree tree = job.kind.tree;
		long end = System.nanoTime() + NANOS_PER_TICK;
		int left = tree.blocksPerTick();
		int part = job.part, next = job.next;
		Set<ServerPlayer> inTheWay = new HashSet<>();
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		// only players near the tree can be in the way
		List<ServerPlayer> near = level.players().stream()
				.filter(p -> Math.abs(p.getX() - job.base.getX()) < 300 && Math.abs(p.getZ() - job.base.getZ()) < 300).toList();

		work:
		while (part < tree.parts() && left > 0 && System.nanoTime() < end) {
			if (!tree.ready(job.seed, job.heightLimit, part)) {
				break;                                       // still being worked out on another thread
			}
			if (!tree.hasBlocks(job.seed, job.base, job.heightLimit, part, level.getMinY(), level.getMaxY())) {
				part++;
				next = 0;
				continue;
			}
			GrowingTree.Part blocks = part(job, part);
			while (next < blocks.size()) {
				// blocks that can't be placed cost no quota, so the time limit is checked here too
				if (left == 0 || (next & 255) == 255 && next > job.next && System.nanoTime() >= end) {
					break work;
				}
				pos.set(job.base.getX() + blocks.x()[next], job.base.getY() + blocks.y()[next], job.base.getZ() + blocks.z()[next]);
				if (!level.isOutsideBuildHeight(pos)) {
					if (level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4) == null) {
						level.getChunkSource().addTicketWithRadius(TICKET, ChunkPos.containing(pos), 0);
						break work;                          // go on when the chunk is there
					}
					boolean placed = tree.place(level, job.seed, job.base, job.heightLimit, blocks, next, pos.immutable());
					for (ServerPlayer player : near) {
						if (player.getBoundingBox().intersects(pos.getX(), pos.getY(), pos.getZ(),
								pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1)) {
							inTheWay.add(player);
						}
					}
					if (placed) {
						left--;
					}
				}
				next++;
			}
			part++;
			next = 0;
		}
		inTheWay.forEach(player -> lift(level, player));
		if (part < tree.parts()) {
			askForChunks(level, job, part);
		}
		return part < tree.parts() ? new Job(job.kind, job.seed, job.base, job.heightLimit, part, next) : null;
	}

	private GrowingTree.Part part(Job job, int index) {
		Cached cached = cache.get(job.kind);
		if (cached == null || cached.index != index || cached.seed != job.seed || !cached.base.equals(job.base)) {
			cached = new Cached(job.seed, job.base, index, job.kind.tree.part(job.seed, job.base, job.heightLimit, index));
			cache.put(job.kind, cached);
		}
		return cached.part;
	}

	/** Only the mother tree has many parts, each inside one chunk: ask for the coming ones early. */
	private static void askForChunks(ServerLevel level, Job job, int part) {
		if (job.kind.tree instanceof ChunkParts parts) {
			int asked = 0;
			for (int i = part; i < Math.min(part + LOOK_AHEAD, job.kind.tree.parts()) && asked < AHEAD; i += parts.partsPerChunk()) {
				if (job.kind.tree.hasBlocks(job.seed, job.base, job.heightLimit, i, level.getMinY(), level.getMaxY())) {
					level.getChunkSource().addTicketWithRadius(TICKET, parts.chunkOf(job.base, i), 0);
					asked++;
				}
			}
		}
	}

	/** For trees whose every part lies inside one chunk. */
	public interface ChunkParts {
		int partsPerChunk();

		ChunkPos chunkOf(BlockPos base, int part);
	}

	/** A block just grew inside a player: lift them on top of the wood or leaves. */
	private static void lift(ServerLevel level, ServerPlayer player) {
		if (player.isSpectator() || level.noCollision(player)) {
			return;
		}
		for (int up = 1; player.getY() + up <= level.getMaxY() + 1; up++) {
			if (level.noCollision(player, player.getBoundingBox().move(0, up, 0))) {
				player.teleportTo(player.getX(), player.getY() + up, player.getZ());
				player.resetFallDistance();
				return;
			}
		}
	}
}
