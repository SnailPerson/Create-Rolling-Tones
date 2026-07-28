package dev.mrmulle.rollingtones.sound;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Optional;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.world.phys.Vec3;

public final class WheelSoundManager {
    private static final Set<WheelSoundController> CONTROLLERS =
            Collections.newSetFromMap(new WeakHashMap<>());

    private WheelSoundManager() {
    }

    static void register(WheelSoundController controller) {
        CONTROLLERS.add(controller);
    }

    public static int controllerCount() {
        return CONTROLLERS.size();
    }

    public static Optional<WheelObservation> nearestObservation(Vec3 position) {
        return CONTROLLERS.stream()
                .map(WheelSoundController::lastObservation)
                .filter(observation -> observation != null)
                .min(Comparator.comparingDouble(
                        observation -> observation.worldPosition().distanceToSqr(position)
                ));
    }

    public static void stopAll() {
        for (WheelSoundController controller : new ArrayList<>(CONTROLLERS)) {
            controller.stopImmediately();
        }
        CONTROLLERS.clear();
    }

    public static void invalidateSoundEngine() {
        for (WheelSoundController controller : new ArrayList<>(CONTROLLERS)) {
            controller.invalidateSoundEngine();
        }
    }
}
