package dev.mrmulle.rollingtones.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class RollingTonesClientConfig {
    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.DoubleValue GLOBAL_VOLUME;
    public static final ModConfigSpec.DoubleValue ROLLING_VOLUME;
    public static final ModConfigSpec.DoubleValue SKIDDING_VOLUME;
    public static final ModConfigSpec.DoubleValue MAX_DISTANCE;

    public static final ModConfigSpec.DoubleValue ROLL_START_SPEED;
    public static final ModConfigSpec.DoubleValue ROLL_FULL_SPEED;
    public static final ModConfigSpec.DoubleValue ROLL_MIN_PITCH;
    public static final ModConfigSpec.DoubleValue ROLL_MAX_PITCH;

    public static final ModConfigSpec.DoubleValue SKID_START_SPEED;
    public static final ModConfigSpec.DoubleValue SKID_FULL_SPEED;
    public static final ModConfigSpec.DoubleValue SKID_MIN_PITCH;
    public static final ModConfigSpec.DoubleValue SKID_MAX_PITCH;

    public static final ModConfigSpec.DoubleValue FADE_FACTOR;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.comment(
                "Client-only master controls. Detailed per-surface, per-block, and",
                "per-wheel tuning lives in config/rollingtones/tuning.json."
        ).push("volume");
        GLOBAL_VOLUME = builder
                .comment("Master multiplier for every Rolling Tones wheel sound.")
                .defineInRange("global", 0.55, 0.0, 4.0);
        ROLLING_VOLUME = builder
                .comment("Additional multiplier for rolling loops.")
                .defineInRange("rolling", 1.0, 0.0, 4.0);
        SKIDDING_VOLUME = builder
                .comment("Additional multiplier for lateral skid/drift loops.")
                .defineInRange("skidding", 0.8, 0.0, 4.0);
        MAX_DISTANCE = builder
                .comment("Manual attenuation distance in blocks (needed for stereo roll assets).")
                .defineInRange("maxDistance", 42.0, 4.0, 256.0);
        builder.pop();

        builder.comment("Speed is measured in blocks per game tick.").push("rolling");
        ROLL_START_SPEED = builder
                .comment("Below this traversal/spin speed, wheels stay silent.")
                .defineInRange("startSpeed", 0.0125, 0.0, 2.0);
        ROLL_FULL_SPEED = builder
                .comment("Speed at which the rolling volume curve reaches full strength.")
                .defineInRange("fullSpeed", 0.35, 0.001, 4.0);
        ROLL_MIN_PITCH = builder
                .comment("Base pitch at the rolling threshold, before surface/wheel tuning.")
                .defineInRange("minPitch", 0.78, 0.5, 2.0);
        ROLL_MAX_PITCH = builder
                .comment("Base pitch at full rolling speed.")
                .defineInRange("maxPitch", 1.12, 0.5, 2.0);
        builder.pop();

        builder.push("skidding");
        SKID_START_SPEED = builder
                .comment("Below this lateral speed, small drifts stay silent.")
                .defineInRange("startSpeed", 0.025, 0.0, 2.0);
        SKID_FULL_SPEED = builder
                .comment("Lateral speed at which skid volume reaches full strength.")
                .defineInRange("fullSpeed", 0.30, 0.001, 4.0);
        SKID_MIN_PITCH = builder
                .comment("Base pitch at the skid threshold.")
                .defineInRange("minPitch", 0.88, 0.5, 2.0);
        SKID_MAX_PITCH = builder
                .comment("Base pitch at full lateral slip; intentionally only a modest rise.")
                .defineInRange("maxPitch", 1.08, 0.5, 2.0);
        builder.pop();

        builder.push("smoothing");
        FADE_FACTOR = builder
                .comment("Per-tick fade/chase factor. Higher values react faster.")
                .defineInRange("fadeFactor", 0.22, 0.02, 1.0);
        builder.pop();

        SPEC = builder.build();
    }

    private RollingTonesClientConfig() {
    }
}
