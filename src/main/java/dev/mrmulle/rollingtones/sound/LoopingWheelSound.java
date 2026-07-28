package dev.mrmulle.rollingtones.sound;

import dev.mrmulle.rollingtones.config.RollingTonesClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public final class LoopingWheelSound extends AbstractTickableSoundInstance {
    private static final long UPDATE_TIMEOUT_TICKS = 4L;
    private static final float STOP_EPSILON = 0.001F;

    private float targetVolume;
    private float targetPitch;
    private Vec3 targetPosition;
    private long lastUpdate;
    private boolean fadingOut;

    public LoopingWheelSound(
            ResourceLocation event,
            Vec3 position,
            float initialPitch,
            long gameTime
    ) {
        super(
                SoundEvent.createVariableRangeEvent(event),
                SoundSource.BLOCKS,
                SoundInstance.createUnseededRandom()
        );
        this.looping = true;
        this.delay = 0;
        this.attenuation = SoundInstance.Attenuation.NONE;
        this.relative = false;
        this.volume = STOP_EPSILON;
        this.pitch = initialPitch;
        this.targetPitch = initialPitch;
        this.targetPosition = position;
        this.lastUpdate = gameTime;
        setPosition(position);
    }

    public void updateTarget(float volume, float pitch, Vec3 position, long gameTime) {
        this.targetVolume = Math.max(0.0F, volume);
        this.targetPitch = (float) SoundMath.clamp(pitch, 0.5, 2.0);
        this.targetPosition = position;
        this.lastUpdate = gameTime;
        this.fadingOut = false;
    }

    public void fadeOut() {
        this.targetVolume = 0.0F;
        this.fadingOut = true;
    }

    public void stopImmediately() {
        this.volume = 0.0F;
        stop();
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }

    @Override
    public void tick() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            stopImmediately();
            return;
        }

        long gameTime = minecraft.level.getGameTime();
        if (gameTime - lastUpdate > UPDATE_TIMEOUT_TICKS) {
            fadingOut = true;
            targetVolume = 0.0F;
        }

        setPosition(targetPosition);

        Entity camera = minecraft.getCameraEntity();
        double distanceGain = 0.0;
        if (camera != null) {
            distanceGain = SoundMath.distanceGain(
                    camera.getEyePosition().distanceTo(targetPosition),
                    RollingTonesClientConfig.MAX_DISTANCE.get()
            );
        }

        float desiredVolume = (float) (targetVolume * distanceGain);
        float chase = RollingTonesClientConfig.FADE_FACTOR.get().floatValue();
        this.volume += (desiredVolume - this.volume) * chase;
        this.pitch += (targetPitch - this.pitch) * Math.min(1.0F, chase * 1.5F);

        if (fadingOut && targetVolume <= 0.0F && volume <= STOP_EPSILON) {
            stopImmediately();
        }
    }

    private void setPosition(Vec3 position) {
        this.x = position.x;
        this.y = position.y;
        this.z = position.z;
    }
}
