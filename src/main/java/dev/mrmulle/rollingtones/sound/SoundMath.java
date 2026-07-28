package dev.mrmulle.rollingtones.sound;

public final class SoundMath {
    private SoundMath() {
    }

    public static double intensity(double speed, double startSpeed, double fullSpeed) {
        if (speed <= startSpeed) {
            return 0.0;
        }
        if (fullSpeed <= startSpeed) {
            return 1.0;
        }
        double linear = clamp((speed - startSpeed) / (fullSpeed - startSpeed), 0.0, 1.0);
        double smooth = linear * linear * (3.0 - 2.0 * linear);
        return Math.pow(smooth, 1.15);
    }

    public static double pitch(
            double intensity,
            double minimumPitch,
            double maximumPitch
    ) {
        return minimumPitch + (maximumPitch - minimumPitch) * Math.sqrt(clamp(intensity, 0.0, 1.0));
    }

    public static double distanceGain(double distance, double maximumDistance) {
        if (maximumDistance <= 0.0 || distance >= maximumDistance) {
            return 0.0;
        }
        double normalized = clamp(distance / maximumDistance, 0.0, 1.0);
        double inverse = 1.0 - normalized;
        return inverse * inverse * (3.0 - 2.0 * inverse);
    }

    public static double clamp(double value, double minimum, double maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }
}
