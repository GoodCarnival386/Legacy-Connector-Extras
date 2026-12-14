package org.kylepitcock.legacyconnector.extras.ports.patch;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.kylepitcock.legacyconnector.loader.api.LegacyClassPatcher;
import org.objectweb.asm.tree.ClassNode;

/**
 * The port fixes as a Legacy Connector class patcher (loader API 1.0): runs in the loader, while the 1.7.10 jars are translated. Loaded in
 * the loader's own class loader, so this package uses only the loader API, ASM and the JDK. Obeys the Extras config file
 * ({@code enabled} and {@code features.port_fixes}) as it is on disk when the game starts.
 */
public final class PortPatcher implements LegacyClassPatcher {
    static final String CONFIG = "legacyconnector_extras-common.toml";
    private final Map<String, List<PortFix>> byClass = new HashMap<>();
    private volatile boolean on = true;

    public PortPatcher() {
        for (PortFix fix : Registry.all()) byClass.computeIfAbsent(fix.owner(), k -> new ArrayList<>()).add(fix);
    }

    @Override
    public String id() {
        return "port_fixes";
    }

    @Override
    public void configure(Path gameDirectory) {
        on = enabled(gameDirectory.resolve("config").resolve(CONFIG));
    }

    /** False when the Extras config turns Extras or the feature off; true when the file is missing or unreadable (the defaults). */
    static boolean enabled(Path config) {
        List<String> lines;
        try {
            lines = Files.readAllLines(config, StandardCharsets.UTF_8);
        } catch (IOException e) {
            return true;
        }
        String section = "";
        for (String raw : lines) {
            String line = raw.strip();
            int hash = line.indexOf('#');
            if (hash >= 0) line = line.substring(0, hash).strip();
            if (line.isEmpty()) continue;
            if (line.startsWith("[")) {
                section = line.replace("[", "").replace("]", "").strip();
                continue;
            }
            int eq = line.indexOf('=');
            if (eq < 0) continue;
            String key = line.substring(0, eq).strip();
            boolean off = line.substring(eq + 1).strip().equalsIgnoreCase("false");
            if (off && section.isEmpty() && key.equals("enabled")) return false;
            if (off && section.equals("features") && key.equals("port_fixes")) return false;
        }
        return true;
    }

    @Override
    public Set<String> targets(String minecraftVersion) {
        return on && "1.7.10".equals(minecraftVersion) ? byClass.keySet() : Set.of();
    }

    @Override
    public List<String> patch(ClassNode node, String minecraftVersion) {
        List<PortFix> fixes = byClass.get(node.name);
        if (fixes == null) return List.of();
        List<String> notes = new ArrayList<>();
        for (PortFix fix : fixes) {
            try {
                if (fix.apply(node)) notes.add(fix.note());
            } catch (RuntimeException e) {
                notes.add("A fix of " + node.name + " was skipped (" + e + ")");
            }
        }
        return notes;
    }
}
