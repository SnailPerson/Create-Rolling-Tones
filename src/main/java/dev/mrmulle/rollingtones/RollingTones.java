package dev.mrmulle.rollingtones;

import dev.mrmulle.rollingtones.client.ClientEvents;
import dev.mrmulle.rollingtones.config.RollingTonesClientConfig;
import dev.mrmulle.rollingtones.config.TuningManager;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(value = RollingTones.MOD_ID, dist = Dist.CLIENT)
public final class RollingTones {
    public static final String MOD_ID = "rollingtones";
    public static final Logger LOGGER = LoggerFactory.getLogger("Rolling Tones");

    public RollingTones(IEventBus modBus, ModContainer container) {
        modBus.addListener(RollingTones::clientSetup);
        modBus.addListener(ClientEvents::onSoundEngineLoad);
        container.registerConfig(
                ModConfig.Type.CLIENT,
                RollingTonesClientConfig.SPEC,
                "rollingtones-client.toml"
        );

        NeoForge.EVENT_BUS.addListener(ClientEvents::registerCommands);
        NeoForge.EVENT_BUS.addListener(ClientEvents::onLogout);

        TuningManager.reload();
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            String terrainResultName = "dev.ryanhcode.offroad.content.blocks.wheel_mount."
                    + "WheelMountBlockEntity$TerrainCastResult";
            try {
                Class<?> terrainResult = Class.forName(terrainResultName);
                Class<?> accessor = Class.forName(
                        "dev.mrmulle.rollingtones.mixin.TerrainCastResultAccessor"
                );
                if (!accessor.isAssignableFrom(terrainResult)) {
                    throw new IllegalStateException(
                            "Offroad terrain contact accessor was not applied"
                    );
                }
                LOGGER.info("Verified the Offroad 1.3.0 wheel contact integration");
            } catch (ClassNotFoundException error) {
                throw new IllegalStateException(
                        "Rolling Tones could not find the Offroad 1.3.0 wheel API",
                        error
                );
            }
        });
    }
}
