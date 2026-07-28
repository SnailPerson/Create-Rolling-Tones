package dev.mrmulle.rollingtones.client;

import com.mojang.brigadier.Command;
import dev.mrmulle.rollingtones.config.TuningManager;
import dev.mrmulle.rollingtones.sound.WheelObservation;
import dev.mrmulle.rollingtones.sound.WheelSoundManager;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.sound.SoundEngineLoadEvent;

public final class ClientEvents {
    private ClientEvents() {
    }

    public static void registerCommands(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("rollingtones")
                        .then(Commands.literal("reload").executes(context -> {
                            TuningManager.ReloadResult result = TuningManager.reload();
                            String key = result.success()
                                    ? "rollingtones.command.reload.success"
                                    : "rollingtones.command.reload.failed";
                            context.getSource().sendSuccess(
                                    () -> Component.translatable(key, result.message()),
                                    false
                            );
                            return result.success() ? Command.SINGLE_SUCCESS : 0;
                        }))
                        .then(Commands.literal("status").executes(context -> {
                            context.getSource().sendSuccess(
                                    () -> Component.translatable(
                                            "rollingtones.command.status",
                                            WheelSoundManager.controllerCount(),
                                            TuningManager.generation()
                                    ),
                                    false
                            );
                            return Command.SINGLE_SUCCESS;
                        }))
                        .then(Commands.literal("diagnose").executes(context -> {
                            if (Minecraft.getInstance().player == null) {
                                context.getSource().sendFailure(
                                        Component.literal("Rolling Tones: no client world is loaded.")
                                );
                                return 0;
                            }
                            WheelObservation observation = WheelSoundManager
                                    .nearestObservation(Minecraft.getInstance().player.position())
                                    .orElse(null);
                            if (observation == null) {
                                context.getSource().sendFailure(
                                        Component.literal("Rolling Tones: no wheel has been observed yet.")
                                );
                                return 0;
                            }
                            context.getSource().sendSuccess(
                                    () -> Component.literal(String.format(
                                            Locale.ROOT,
                                            "Rolling Tones: wheel=%s, block=%s, surface=%s, "
                                                    + "roll=%.4f blocks/tick, lateral=%.4f blocks/tick, "
                                                    + "radius=%.3f",
                                            observation.wheelId(),
                                            observation.blockId(),
                                            observation.surface().configName(),
                                            observation.rollingSpeed(),
                                            observation.lateralSpeed(),
                                            observation.radius()
                                    )),
                                    false
                            );
                            return Command.SINGLE_SUCCESS;
                        }))
                        .then(Commands.literal("config").executes(context -> {
                            context.getSource().sendSuccess(
                                    () -> Component.translatable(
                                            "rollingtones.command.open_config",
                                            TuningManager.path().getParent().toAbsolutePath()
                                    ),
                                    false
                            );
                            return Command.SINGLE_SUCCESS;
                        }))
        );
    }

    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        WheelSoundManager.stopAll();
    }

    public static void onSoundEngineLoad(SoundEngineLoadEvent event) {
        WheelSoundManager.invalidateSoundEngine();
    }
}
