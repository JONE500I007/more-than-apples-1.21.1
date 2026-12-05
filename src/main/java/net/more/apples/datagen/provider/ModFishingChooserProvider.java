package net.more.apples.datagen.provider;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;

/**
 * Replaces vanilla's fish and treasure tables: with the effect Call of Apple, or in the apple biomes, the apple table
 * is used; otherwise the normal one.
 *
 * <p>Written as plain JSON because Fabric's loot datagen can't point one loot table at another by name. The tables
 * they point at are in FishingLoot.
 */
public class ModFishingChooserProvider implements DataProvider {
    private final PackOutput.PathProvider paths;

    public ModFishingChooserProvider(FabricPackOutput output) {
        this.paths = output.createPathProvider(PackOutput.Target.DATA_PACK, "loot_table");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        // which biomes count (note: the frosty apple biome counts for fish, but not for treasure)
        return CompletableFuture.allOf(
                save(cache, "fish", List.of("apple_grove", "golden_apple_orchard", "frosty_apple")),
                save(cache, "treasure", List.of("apple_grove", "golden_apple_orchard")));
    }

    private CompletableFuture<?> save(CachedOutput cache, String kind, List<String> biomes) {
        JsonObject effect = new JsonObject();
        effect.addProperty("type", "more-than-apples:angler_has_effect");
        effect.addProperty("effect", "more-than-apples:call_of_apple");

        JsonArray names = new JsonArray();
        biomes.forEach(biome -> names.add("more-than-apples:" + biome));
        JsonObject predicate = new JsonObject();
        predicate.add("biomes", names);
        JsonObject inBiomes = new JsonObject();
        inBiomes.addProperty("type", "minecraft:location_check");
        inBiomes.add("predicate", predicate);

        // the first child that applies is used
        JsonArray children = new JsonArray();
        children.add(table("apple_biome_" + kind, effect));
        children.add(table("apple_biome_" + kind, inBiomes));
        children.add(table("normal_" + kind, null));

        JsonObject alternatives = new JsonObject();
        alternatives.addProperty("type", "minecraft:alternatives");
        alternatives.add("children", children);
        JsonArray entries = new JsonArray();
        entries.add(alternatives);
        JsonObject pool = new JsonObject();
        pool.addProperty("rolls", 1);
        pool.add("entries", entries);
        JsonArray pools = new JsonArray();
        pools.add(pool);
        JsonObject root = new JsonObject();
        root.addProperty("type", "minecraft:fishing");
        root.add("pools", pools);
        root.addProperty("random_sequence", "minecraft:gameplay/fishing/" + kind);

        return DataProvider.saveStable(cache, root,
                paths.json(Identifier.withDefaultNamespace("gameplay/fishing/" + kind)));
    }

    private static JsonObject table(String name, JsonObject condition) {
        JsonObject entry = new JsonObject();
        entry.addProperty("type", "minecraft:loot_table");
        entry.addProperty("value", "more-than-apples:gameplay/fishing/" + name);
        if (condition != null) {
            entry.add("condition", condition);
        }
        return entry;
    }

    @Override
    public String getName() {
        return "Fishing tables that choose between the apple and the normal tables";
    }
}
