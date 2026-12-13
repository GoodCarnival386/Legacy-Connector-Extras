package org.kylepitcock.legacyconnector.extras;

import java.util.List;
import net.neoforged.fml.ModList;

/** The registry of all features. Add a new feature here (and to the README table); {@code FeatureRegistryTest} checks both. */
public final class Features {
    /** All features, in README order. No features are included yet. */
    public static final List<ExtrasFeature> ALL = List.of();

    private Features() {}

    /** Whether the feature is switched on in the config, the master switch is on, and its required mods are installed. */
    public static boolean active(ExtrasFeature feature) {
        if (!ExtrasConfig.MASTER.get() || !ExtrasConfig.enabled(feature)) return false;
        ModList mods = ModList.get();
        for (String id : feature.requiredMods()) {
            if (mods == null || !mods.isLoaded(id)) return false;
        }
        return true;
    }
}
