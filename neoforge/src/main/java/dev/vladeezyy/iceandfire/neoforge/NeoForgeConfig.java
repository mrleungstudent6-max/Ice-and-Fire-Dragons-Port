package dev.vladeezyy.iceandfire.neoforge;

import dev.vladeezyy.iceandfire.platform.ConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec;
import paulevs.edenring.ModParts;

/** A ModConfigSpec built from a common {@link ConfigSpec}, its values bound to it (the same TOML files as before) */
final class NeoForgeConfig {
    private NeoForgeConfig() {}

    static ModConfigSpec build(ConfigSpec spec) {
        return build(spec, new ModConfigSpec.Builder());
    }

    /** With "content" first: what to play. ModParts reads it itself, before the mixins; here it stays in the file */
    static ModConfigSpec buildWithContent(ConfigSpec spec) {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.comment(ModParts.configLines().stream().filter(line -> line.startsWith("#")).map(line -> line.substring(1)).toArray(String[]::new));
        // The default is what this start read, not "ice_and_fire": the config library can read the file while it is being written,
        // take it for empty and put the defaults back. The next start would then take the other mod out of the worlds.
        builder.gameRestart().define("content", ModParts.CONTENT, value -> value instanceof String content && ModParts.isContent(content));
        return build(spec, builder);
    }

    private static ModConfigSpec build(ConfigSpec spec, ModConfigSpec.Builder builder) {
        for (ConfigSpec.ConfigValue<?> value : spec.values()) {
            if (!value.comment().isEmpty()) {
                builder.comment(value.comment().toArray(String[]::new));
            }
            builder.translation(value.path().getLast());
            if (value instanceof ConfigSpec.BooleanValue bool) {
                bool.bind(builder.define(value.path(), (boolean) bool.defaultValue()));
            } else if (value instanceof ConfigSpec.IntValue integer) {
                integer.bind(builder.defineInRange(value.path(), (int) integer.defaultValue(), integer.min(), integer.max()));
            } else if (value instanceof ConfigSpec.DoubleValue number) {
                number.bind(builder.defineInRange(value.path(), (double) number.defaultValue(), number.min(), number.max()));
            }
        }
        return builder.build();
    }
}
