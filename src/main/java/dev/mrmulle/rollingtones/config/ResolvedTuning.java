package dev.mrmulle.rollingtones.config;

public record ResolvedTuning(
        double rollingVolume,
        double rollingPitch,
        double skiddingVolume,
        double skiddingPitch
) {
    public static final ResolvedTuning IDENTITY = new ResolvedTuning(1.0, 1.0, 1.0, 1.0);

    public ResolvedTuning multiply(ResolvedTuning other) {
        return new ResolvedTuning(
                rollingVolume * other.rollingVolume,
                rollingPitch * other.rollingPitch,
                skiddingVolume * other.skiddingVolume,
                skiddingPitch * other.skiddingPitch
        );
    }
}
