package dev.mrmulle.rollingtones.sound;

import dev.mrmulle.rollingtones.config.ResolvedTuning;
import dev.mrmulle.rollingtones.config.RollingTonesClientConfig;
import dev.mrmulle.rollingtones.config.TuningManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public final class WheelSoundController {
    private static final float START_THRESHOLD = 0.002F;
    private static final long FAILED_START_RETRY_TICKS = 20L;

    private LoopingWheelSound rolling;
    private ResourceLocation rollingEvent;
    private long rollingLastStart = Long.MIN_VALUE;
    private LoopingWheelSound skidding;
    private ResourceLocation skiddingEvent;
    private long skiddingLastStart = Long.MIN_VALUE;
    private WheelObservation lastObservation;

    public WheelSoundController() {
        WheelSoundManager.register(this);
    }

    public void update(WheelObservation observation) {
        this.lastObservation = observation;

        ResolvedTuning tuning = TuningManager.resolve(
                observation.surface(),
                observation.blockState(),
                observation.blockId(),
                observation.wheelId(),
                observation.radius()
        );

        double rollIntensity = SoundMath.intensity(
                observation.rollingSpeed(),
                RollingTonesClientConfig.ROLL_START_SPEED.get(),
                RollingTonesClientConfig.ROLL_FULL_SPEED.get()
        );
        double skidIntensity = SoundMath.intensity(
                observation.lateralSpeed(),
                RollingTonesClientConfig.SKID_START_SPEED.get(),
                RollingTonesClientConfig.SKID_FULL_SPEED.get()
        );

        float rollingVolume = (float) (
                RollingTonesClientConfig.GLOBAL_VOLUME.get()
                        * RollingTonesClientConfig.ROLLING_VOLUME.get()
                        * tuning.rollingVolume()
                        * rollIntensity
        );
        float skiddingVolume = (float) (
                RollingTonesClientConfig.GLOBAL_VOLUME.get()
                        * RollingTonesClientConfig.SKIDDING_VOLUME.get()
                        * tuning.skiddingVolume()
                        * skidIntensity
        );

        float rollingPitch = (float) (
                SoundMath.pitch(
                        rollIntensity,
                        RollingTonesClientConfig.ROLL_MIN_PITCH.get(),
                        RollingTonesClientConfig.ROLL_MAX_PITCH.get()
                ) * tuning.rollingPitch()
        );
        float skiddingPitch = (float) (
                SoundMath.pitch(
                        skidIntensity,
                        RollingTonesClientConfig.SKID_MIN_PITCH.get(),
                        RollingTonesClientConfig.SKID_MAX_PITCH.get()
                ) * tuning.skiddingPitch()
        );

        updateRolling(
                observation.surface().rollingSound(),
                rollingVolume,
                rollingPitch,
                observation.worldPosition(),
                observation.gameTime()
        );
        updateSkidding(
                observation.surface().skiddingSound(),
                skiddingVolume,
                skiddingPitch,
                observation.worldPosition(),
                observation.gameTime()
        );
    }

    public void silence() {
        if (rolling != null) {
            rolling.fadeOut();
        }
        if (skidding != null) {
            skidding.fadeOut();
        }
    }

    public void stopImmediately() {
        if (rolling != null) {
            rolling.stopImmediately();
        }
        rolling = null;
        rollingEvent = null;
        rollingLastStart = Long.MIN_VALUE;
        if (skidding != null) {
            skidding.stopImmediately();
        }
        skidding = null;
        skiddingEvent = null;
        skiddingLastStart = Long.MIN_VALUE;
    }

    void invalidateSoundEngine() {
        stopImmediately();
    }

    WheelObservation lastObservation() {
        return lastObservation;
    }

    private void updateRolling(
            @Nullable ResourceLocation event,
            float volume,
            float pitch,
            Vec3 position,
            long gameTime
    ) {
        if (rolling != null && !isActive(rolling)) {
            rolling = null;
        }

        if (!isWithinAudibleRange(position)) {
            stopRollingImmediately();
            return;
        }

        if (event == null || volume <= START_THRESHOLD) {
            if (rolling != null) {
                rolling.fadeOut();
                if (rolling.isStopped()) {
                    rolling = null;
                }
            }
            if (rolling == null) {
                rollingEvent = null;
                rollingLastStart = Long.MIN_VALUE;
            }
            return;
        }

        boolean eventChanged = !event.equals(rollingEvent);
        if (rolling != null && eventChanged) {
            rolling.fadeOut();
            rolling = null;
        }

        if (rolling == null && (eventChanged || canRetry(rollingLastStart, gameTime))) {
            rollingLastStart = gameTime;
            rollingEvent = event;
            rolling = start(event, position, pitch, gameTime);
        }

        if (rolling != null) {
            rolling.updateTarget(volume, pitch, position, gameTime);
        }
    }

    private void updateSkidding(
            @Nullable ResourceLocation event,
            float volume,
            float pitch,
            Vec3 position,
            long gameTime
    ) {
        if (skidding != null && !isActive(skidding)) {
            skidding = null;
        }

        if (!isWithinAudibleRange(position)) {
            stopSkiddingImmediately();
            return;
        }

        if (event == null || volume <= START_THRESHOLD) {
            if (skidding != null) {
                skidding.fadeOut();
                if (skidding.isStopped()) {
                    skidding = null;
                }
            }
            if (skidding == null) {
                skiddingEvent = null;
                skiddingLastStart = Long.MIN_VALUE;
            }
            return;
        }

        boolean eventChanged = !event.equals(skiddingEvent);
        if (skidding != null && eventChanged) {
            skidding.fadeOut();
            skidding = null;
        }

        if (skidding == null && (eventChanged || canRetry(skiddingLastStart, gameTime))) {
            skiddingLastStart = gameTime;
            skiddingEvent = event;
            skidding = start(event, position, pitch, gameTime);
        }

        if (skidding != null) {
            skidding.updateTarget(volume, pitch, position, gameTime);
        }
    }

    private void stopRollingImmediately() {
        if (rolling != null) {
            rolling.stopImmediately();
            rolling = null;
        }
        rollingEvent = null;
        rollingLastStart = Long.MIN_VALUE;
    }

    private void stopSkiddingImmediately() {
        if (skidding != null) {
            skidding.stopImmediately();
            skidding = null;
        }
        skiddingEvent = null;
        skiddingLastStart = Long.MIN_VALUE;
    }

    private static boolean isActive(LoopingWheelSound sound) {
        SoundManager soundManager = Minecraft.getInstance().getSoundManager();
        return !sound.isStopped() && soundManager.isActive(sound);
    }

    private static boolean isWithinAudibleRange(Vec3 position) {
        Entity camera = Minecraft.getInstance().getCameraEntity();
        if (camera == null) {
            return false;
        }
        double maxDistance = RollingTonesClientConfig.MAX_DISTANCE.get();
        return camera.getEyePosition().distanceToSqr(position) <= maxDistance * maxDistance;
    }

    private static boolean canRetry(long lastStart, long gameTime) {
        return lastStart == Long.MIN_VALUE
                || gameTime < lastStart
                || gameTime - lastStart >= FAILED_START_RETRY_TICKS;
    }

    @Nullable
    private static LoopingWheelSound start(
            ResourceLocation event,
            Vec3 position,
            float pitch,
            long gameTime
    ) {
        SoundManager soundManager = Minecraft.getInstance().getSoundManager();
        LoopingWheelSound sound = new LoopingWheelSound(event, position, pitch, gameTime);
        soundManager.play(sound);
        return soundManager.isActive(sound) ? sound : null;
    }
}
