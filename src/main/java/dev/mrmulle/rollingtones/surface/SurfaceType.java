package dev.mrmulle.rollingtones.surface;

import dev.mrmulle.rollingtones.RollingTones;
import java.util.Arrays;
import java.util.Locale;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public enum SurfaceType {
    CLAY("clay", "wheel.roll.clay", "wheel.skid.clay"),
    DIRT("dirt", "wheel.roll.dirt", "wheel.skid.dirt"),
    DIRTLIKE("dirtlike", "wheel.roll.dirtlike", "wheel.skid.dirt"),
    GRASS("grass", "wheel.roll.grass", "wheel.skid.grass"),
    GRAVEL("gravel", "wheel.roll.gravel", "wheel.skid.gravel"),
    LEAVES("leaves", "wheel.roll.leaves", "wheel.skid.grass"),
    METAL("metal", "wheel.roll.metal", "wheel.skid.stone"),
    SNOW("snow", "wheel.roll.snow", "wheel.skid.snow"),
    SAND("sand", "wheel.roll.sand", "wheel.skid.gravel"),
    ICE("ice", "wheel.roll.ice", "wheel.skid.ice"),
    WATER("water", "wheel.roll.water", null),
    HARD("hard", null, "wheel.skid.stone"),
    UNKNOWN("unknown", null, "wheel.skid.undefined"),
    SILENT("silent", null, null);

    private final String configName;
    private final ResourceLocation rollingSound;
    private final ResourceLocation skiddingSound;

    SurfaceType(
            String configName,
            @Nullable String rollingSound,
            @Nullable String skiddingSound
    ) {
        this.configName = configName;
        this.rollingSound = id(rollingSound);
        this.skiddingSound = id(skiddingSound);
    }

    public String configName() {
        return configName;
    }

    @Nullable
    public ResourceLocation rollingSound() {
        return rollingSound;
    }

    @Nullable
    public ResourceLocation skiddingSound() {
        return skiddingSound;
    }

    public static SurfaceType byConfigName(String name) {
        if (name == null) {
            throw new IllegalArgumentException("Surface name may not be null");
        }
        String normalized = name.toLowerCase(Locale.ROOT).trim();
        return Arrays.stream(values())
                .filter(surface -> surface.configName.equals(normalized))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown surface: " + name));
    }

    private static ResourceLocation id(@Nullable String path) {
        return path == null
                ? null
                : ResourceLocation.fromNamespaceAndPath(RollingTones.MOD_ID, path);
    }
}
