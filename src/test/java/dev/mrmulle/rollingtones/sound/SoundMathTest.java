package dev.mrmulle.rollingtones.sound;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

final class SoundMathTest {
    @Test
    void intensityIsSilentAtAndBelowThreshold() {
        assertEquals(0.0, SoundMath.intensity(0.0, 0.02, 0.3));
        assertEquals(0.0, SoundMath.intensity(0.02, 0.02, 0.3));
    }

    @Test
    void intensityRisesSmoothlyAndCapsAtOne() {
        double low = SoundMath.intensity(0.05, 0.02, 0.3);
        double medium = SoundMath.intensity(0.15, 0.02, 0.3);
        double high = SoundMath.intensity(0.28, 0.02, 0.3);

        assertTrue(low > 0.0);
        assertTrue(low < medium);
        assertTrue(medium < high);
        assertEquals(1.0, SoundMath.intensity(1.0, 0.02, 0.3));
    }

    @Test
    void pitchStaysInsideConfiguredEndpoints() {
        assertEquals(0.8, SoundMath.pitch(0.0, 0.8, 1.1));
        assertEquals(1.1, SoundMath.pitch(1.0, 0.8, 1.1));
    }

    @Test
    void distanceGainFadesToSilence() {
        assertEquals(1.0, SoundMath.distanceGain(0.0, 64.0));
        assertTrue(SoundMath.distanceGain(32.0, 64.0) > 0.0);
        assertEquals(0.0, SoundMath.distanceGain(64.0, 64.0));
        assertEquals(0.0, SoundMath.distanceGain(128.0, 64.0));
    }
}
