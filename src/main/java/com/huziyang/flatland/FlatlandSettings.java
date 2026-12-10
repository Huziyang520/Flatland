package com.huziyang.flatland;

import java.util.List;

/** Config values in a form that carries no loader-specific config API. */
public record FlatlandSettings(
        List<String> replaceScope,
        int flatHeight,
        int flatStrength,
        String variant,
        boolean spawnPrefer,
        int configVersion) {
    public static FlatlandSettings defaults() {
        return new FlatlandSettings(
                List.of("minecraft:plains", "minecraft:sunflower_plains", "minecraft:snowy_plains", "minecraft:desert"),
                62,
                100,
                "AUTO",
                true,
                1);
    }
}
