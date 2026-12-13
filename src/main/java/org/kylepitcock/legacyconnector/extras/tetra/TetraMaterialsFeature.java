package org.kylepitcock.legacyconnector.extras.tetra;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.item.Item;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import org.kylepitcock.legacyconnector.extras.ExtrasFeature;
import org.kylepitcock.legacyconnector.extras.catalog.MetalCatalog;
import org.kylepitcock.legacyconnector.extras.catalog.MetalCatalog.Metal;
import org.kylepitcock.legacyconnector.extras.pack.MemoryPack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Tetra materials for other mods' metals and gems. Tetra builds modular tools from data-driven materials and ships them for the vanilla metals
 * and gems only. Every other mod's {@code x_ingot} / {@code x_gem} item becomes a Tetra material the way a Tetra add-on data pack adds one: one
 * material per metal name, stats from the metal's own tool tier (else Tetra's copper or a mid gem), hand-tuned where {@code tetra-material-stats.tsv}
 * has a row (method: docs/Tetra-Material-Tuning.md), tinted with the item texture's average colour. Metals Tetra or its add-ons already have are left alone.
 *
 * <p>Carried over from maxgamer134's Legacy Connector fork (MIT): {@code TetraMaterials}, adapted to the public addon API and a native data pack
 * ({@code AddPackFindersEvent}). Not carried over yet: materials from the legacy ore dictionary and Tinkers' materials (see docs/api-requests.md),
 * hides, scales, fibres, rods, and the fork's own Tetra effects.
 */
public final class TetraMaterialsFeature implements ExtrasFeature {
    private static final Logger LOG = LoggerFactory.getLogger("LegacyConnectorExtras/Tetra");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final List<String> LEVELS = List.of("wood", "gold", "stone", "iron", "diamond", "netherite");
    private static final Pattern STONE = Pattern.compile(".*(stone|rock|rack|flint|obsidian|basalt|granite|diorite|andesite|marble|slate|basanite|limestone).*");

    /** A generated material: the metal and the Tetra category folder it goes in (metal, gem, stone). */
    record Entry(Metal m, String category) {}

    private static volatile List<Entry> entries;

    @Override
    public String key() {
        return "tetra_materials";
    }

    @Override
    public String description() {
        return "Tetra materials for other mods' metals and gems (x_ingot, x_gem items), with hand-tuned stats.";
    }

    @Override
    public List<String> requiredMods() {
        return List.of("tetra");
    }

    @Override
    public void addPacks(AddPackFindersEvent event) {
        PackType type = event.getPackType();
        if (type != PackType.SERVER_DATA && type != PackType.CLIENT_RESOURCES) return;
        List<Entry> all = entries();
        if (all.isEmpty()) return;
        MemoryPack pack = new MemoryPack("legacyconnector_extras_tetra_" + (type == PackType.SERVER_DATA ? "data" : "lang"), "Legacy Connector Extras: Tetra materials", type);
        if (type == PackType.SERVER_DATA) {
            for (Entry e : all) {
                JsonObject o = material(e);
                TetraStatsTable.apply(e, o); // the hand-tuned row, when there is one
                put(pack, "data/tetra/materials/" + e.category() + "/" + e.m().name + ".json", GSON.toJson(o));
                if (e.category().equals("gem")) {
                    String hex = String.format(Locale.ROOT, "%06x", MetalCatalog.color(e.m()) & 0xFFFFFF);
                    put(pack, "data/tetra/materials/socket/" + e.m().name + ".json",
                            GSON.toJson(TetraTuning.socket(o, e.m().name, hex, e.m().stats.harvestLevel() >= 3)));
                }
            }
            TetraStatsTable.report();
            LOG.info("Added {} Tetra materials for other mods' metals and gems: {}", all.size(),
                    all.stream().map(e -> e.category() + "/" + e.m().name + " (" + e.m().stats.source() + ")").toList());
        } else {
            JsonObject lang = new JsonObject();
            for (Entry e : all) {
                String name = sentence(MetalCatalog.title(e.m().name));
                lang.addProperty("tetra.material." + e.m().name, name);
                lang.addProperty("tetra.material." + e.m().name + ".prefix", name);
                if (e.category().equals("gem")) {
                    lang.addProperty("tetra.material.socket_" + e.m().name, name);
                    lang.addProperty("tetra.material.socket_" + e.m().name + ".prefix", name);
                }
            }
            put(pack, "assets/legacyconnector_extras/lang/en_us.json", GSON.toJson(lang));
        }
        event.addRepositorySource(consumer -> consumer.accept(pack.toPack()));
    }

    private static void put(MemoryPack pack, String path, String json) {
        pack.put(path, json.getBytes(StandardCharsets.UTF_8));
    }

    /** Computed once: the registries are complete when the first pack is built. */
    private static synchronized List<Entry> entries() {
        if (entries == null) {
            try {
                entries = collect();
            } catch (RuntimeException | LinkageError e) {
                LOG.warn("Could not collect metals for Tetra materials", e);
                entries = List.of();
            }
        }
        return entries;
    }

    private static List<Entry> collect() {
        Existing existing = existing();
        List<Entry> out = new ArrayList<>();
        for (Metal m : MetalCatalog.collect().values()) {
            if (existing.keys.contains(m.name)) continue;
            String tuned = TetraStatsTable.category(m.name);
            boolean hasRow = tuned != null && (tuned.equals("metal") || tuned.equals("gem") || tuned.equals("stone"));
            if (!MetalCatalog.toolWorthy(m) && !hasRow) continue;
            String category = STONE.matcher(m.name).matches() ? "stone" : m.gem ? "gem" : "metal";
            if (hasRow) category = tuned; // the hand-reviewed category wins over the name guess
            m.items.removeIf(i -> existing.items.contains(BuiltInRegistries.ITEM.getKey(i).toString()));
            if (!m.items.isEmpty()) out.add(new Entry(m, category));
        }
        for (Entry e : out) MetalCatalog.color(e.m());
        return List.copyOf(out);
    }

    private record Existing(Set<String> keys, Set<String> items) {}

    /** The material keys and items of the Tetra materials that exist (Tetra's own and its add-ons' data in mod jars). */
    private static Existing existing() {
        Set<String> keys = new HashSet<>(List.of("iron", "gold", "copper", "netherite", "diamond", "emerald", "amethyst", "lapis", "quartz"));
        Set<String> items = new HashSet<>();
        for (var info : ModList.get().getModFiles()) {
            try {
                Path dir = info.getFile().findResource("data", "tetra", "materials");
                if (dir == null || !Files.isDirectory(dir)) continue;
                try (var walk = Files.walk(dir)) {
                    for (Path file : (Iterable<Path>) walk.filter(f -> f.toString().endsWith(".json"))::iterator) {
                        try {
                            JsonElement e = JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8));
                            if (!e.isJsonObject()) continue;
                            JsonObject o = e.getAsJsonObject();
                            String key = o.has("key") ? o.get("key").getAsString() : null;
                            if (key != null) keys.add(key);
                            JsonObject mat = o.has("material") && o.get("material").isJsonObject() ? o.getAsJsonObject("material") : null;
                            if (mat != null && mat.has("items") && mat.get("items").isJsonArray()) {
                                for (JsonElement i : mat.getAsJsonArray("items")) {
                                    String item = i.getAsString();
                                    items.add(item);
                                    // add-ons name materials "<mod>_<name>" (Tetranomicon: twilightforest_ironwood): the plain name is taken too
                                    ResourceLocation id = ResourceLocation.tryParse(item);
                                    if (key != null && id != null && key.startsWith(id.getNamespace() + "_") && BuiltInRegistries.ITEM.containsKey(id)) {
                                        keys.add(key.substring(id.getNamespace().length() + 1));
                                    }
                                }
                            }
                        } catch (RuntimeException | java.io.IOException ignored) {
                            // a file that does not parse is no material
                        }
                    }
                }
            } catch (RuntimeException | java.io.IOException ignored) {
                // a mod file that cannot be listed has no materials for us
            }
        }
        return new Existing(keys, items);
    }

    private static JsonObject material(Entry e) {
        Metal m = e.m();
        String category = e.category();
        boolean stone = category.equals("stone");
        MetalCatalog.Stats s = m.stats;
        int rank = LEVELS.indexOf(s.level());
        JsonObject o = new JsonObject();
        o.addProperty("key", m.name);
        o.addProperty("category", category);
        o.addProperty("primary", round(clamp(s.damage() + 3.0F, 1.0F, 15.0F)));
        o.addProperty("secondary", stone ? 3.0F + 0.6F * Math.max(0, rank - 2) : m.gem ? 2.9F : 3.8F);
        o.addProperty("tertiary", m.gem || stone ? 0.0F : 3.0F);
        o.addProperty("durability", Math.max(1, s.uses()));
        o.addProperty("integrityCost", rank <= 2 ? 1 : 2);
        o.addProperty("integrityGain", m.gem ? 2 : stone ? 4 : 5);
        o.addProperty("magicCapacity", Math.max(20, Math.min(150, s.enchantability() * 6)));
        o.addProperty("toolLevel", "minecraft:" + s.level());
        o.addProperty("toolEfficiency", round(clamp(s.speed(), 1.0F, 30.0F)));
        TetraTuning.apply(m.name, s, category, o);
        JsonObject tints = new JsonObject();
        String hex = String.format(Locale.ROOT, "%06x", MetalCatalog.color(m) & 0xFFFFFF);
        tints.addProperty("glyph", hex);
        tints.addProperty("texture", hex);
        o.add("tints", tints);
        JsonObject material = new JsonObject();
        JsonArray items = new JsonArray();
        for (Item i : m.items) items.add(BuiltInRegistries.ITEM.getKey(i).toString());
        material.add("items", items);
        o.add("material", material);
        JsonObject required = new JsonObject();
        required.addProperty("hammer_dig", "minecraft:" + (rank <= 2 ? "wood" : rank == 3 ? "gold" : rank == 4 ? "stone" : "iron"));
        o.add("requiredTools", required);
        return o;
    }

    private static float clamp(float v, float lo, float hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    private static float round(float v) {
        return Math.round(v * 10.0F) / 10.0F;
    }

    /** "Crimson Stained Cloth" -> "Crimson stained cloth" (Tetra's names are sentence case). */
    static String sentence(String title) {
        return title.isEmpty() ? title : title.charAt(0) + title.substring(1).toLowerCase(Locale.ROOT);
    }
}
