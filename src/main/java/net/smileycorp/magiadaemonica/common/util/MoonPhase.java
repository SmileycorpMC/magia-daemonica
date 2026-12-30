package net.smileycorp.magiadaemonica.common.util;

import net.minecraft.world.World;

import java.util.Locale;

public enum MoonPhase {

    FULL_MOON,
    WANING_GIBBOUS,
    LAST_QUARTER,
    WANING_CRESCENT,
    NEW_MOON,
    WAXING_CRESCENT,
    FIRST_QUARTER,
    WAXING_GIBBOUS;

    private final String name;

    MoonPhase() {
        this.name = "moon_phase." + name().toLowerCase(Locale.US);
    }

    public static MoonPhase get(World world) {
        return get((byte) world.getMoonPhase());
    }

    public String getName() {
        return name;
    }

    public static MoonPhase get(byte b) {
        return values()[b % values().length];
    }

}
