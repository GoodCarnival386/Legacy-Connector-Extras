package org.kylepitcock.legacyconnector.extras;

import java.util.List;
import net.neoforged.fml.ModList;

/** The registry of all features. Add a new feature here (and to the README table); {@code FeatureRegistryTest} checks both. */
public final class Features {
    /** All features, in README order.  */
    public static final List<ExtrasFeature> ALL = List.of(new org.kylepitcock.legacyconnector.extras.tetra.TetraMaterialsFeature());

    private Features() {}

    /** Whether the feature is switched on in the config, the master switch is on, and its required mods are installed. */
    public static boolean active(ExtrasFeature feature) {
        try {
            if (!ExtrasConfig.MASTER.get() || !ExtrasConfig.enabled(feature)) return false;
        } catch (IllegalStateException notLoaded) {
            return false; // the config is not loaded yet: nothing is switched on
        }
        ModList mods = ModList.get();
        for (String id : feature.requiredMods()) {
            if (mods == null || !mods.isLoaded(id)) return false;
        }
        return true;
    }
}
