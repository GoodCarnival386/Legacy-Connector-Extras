package org.kylepitcock.legacyconnector.extras;

import java.util.List;

/**
 * One switchable feature of Extras. Every feature class is listed in {@link Features#ALL}; the config spec, the README table and the
 * unit test are all driven from that list, so a feature without a config key cannot exist.
 */
public interface ExtrasFeature {
    /** Config key (lower_snake_case), unique. Appears in {@code legacyconnector_extras-common.toml} under {@code [features]}. */
    String key();

    /** One line for the config comment and the README table. */
    String description();

    /** Whether the feature is on after a fresh install (it still needs its {@link #requiredMods()}). */
    default boolean defaultEnabled() {
        return true;
    }

    /** Mod ids that must be installed (legacy or modern) for the feature to do anything; empty means none needed. */
    default List<String> requiredMods() {
        return List.of();
    }

    /** Whether changing the switch needs a game restart (said in the config comment and the README). */
    default boolean needsRestart() {
        return true;
    }

    /** Called once at LOAD_COMPLETE when the feature is enabled and its required mods are present; never called otherwise. */
    default void onLegacyLoadComplete() {}
}
