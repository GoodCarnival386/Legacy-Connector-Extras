package org.kylepitcock.legacyconnector.extras;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;

/** Legacy Connector Extras: optional features for Legacy Connector. The work happens in {@link ExtrasAddon}. */
@Mod(ExtrasMod.ID)
public final class ExtrasMod {
    public static final String ID = "legacyconnector_extras";

    public ExtrasMod(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.COMMON, ExtrasConfig.SPEC);
        if (FMLEnvironment.dist == Dist.CLIENT) ExtrasClient.register(container);
    }
}
