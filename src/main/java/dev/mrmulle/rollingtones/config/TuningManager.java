package dev.mrmulle.rollingtones.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import dev.mrmulle.rollingtones.RollingTones;
import dev.mrmulle.rollingtones.surface.SurfaceType;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.loading.FMLPaths;

public final class TuningManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FMLPaths.CONFIGDIR.get()
            .resolve("rollingtones")
            .resolve("tuning.json");
    private static final AtomicInteger GENERATION = new AtomicInteger();

    private static volatile LoadedTuning current = new LoadedTuning(new TuningData(), List.of());

    private TuningManager() {
    }

    public static ReloadResult reload() {
        try {
            ensureFileExists();
            TuningData loaded;
            try (Reader reader = Files.newBufferedReader(PATH, StandardCharsets.UTF_8)) {
                loaded = GSON.fromJson(reader, TuningData.class);
            }
            validate(loaded);
            current = new LoadedTuning(loaded, compileTags(loaded));
            int generation = GENERATION.incrementAndGet();
            RollingTones.LOGGER.info(
                    "Loaded Rolling Tones tuning generation {} from {}",
                    generation,
                    PATH.toAbsolutePath()
            );
            return new ReloadResult(true, PATH.toAbsolutePath().toString());
        } catch (IOException | JsonParseException | IllegalArgumentException error) {
            RollingTones.LOGGER.error(
                    "Could not reload Rolling Tones tuning from {}; keeping generation {}",
                    PATH.toAbsolutePath(),
                    GENERATION.get(),
                    error
            );
            return new ReloadResult(false, error.getMessage());
        }
    }

    public static Path path() {
        return PATH;
    }

    public static int generation() {
        return GENERATION.get();
    }

    public static SurfaceType blockSurfaceOverride(BlockState state, ResourceLocation blockId) {
        TuningData.BlockTuning block = blockTuning(current, state, blockId);
        if (block == null || block.surface == null || block.surface.isBlank()) {
            return null;
        }
        return SurfaceType.byConfigName(block.surface);
    }

    public static ResolvedTuning resolve(
            SurfaceType surface,
            BlockState state,
            ResourceLocation blockId,
            ResourceLocation wheelId,
            float radius
    ) {
        ResolvedTuning resolved = surfaceTuning(surface);

        TuningData.BlockTuning block = blockTuning(current, state, blockId);
        if (block != null) {
            resolved = resolved.multiply(fromChannels(block.rolling, block.skidding));
        }

        resolved = resolved.multiply(wheelTuning(wheelId, radius));
        return resolved;
    }

    private static ResolvedTuning surfaceTuning(SurfaceType surface) {
        TuningData.SurfaceTuning tuning = current.data.surfaces.get(surface.configName());
        if (tuning == null) {
            return ResolvedTuning.IDENTITY;
        }
        return fromChannels(tuning.rolling, tuning.skidding);
    }

    private static ResolvedTuning wheelTuning(ResourceLocation wheelId, float radius) {
        TuningData.WheelTuning tuning = current.data.wheels.get(wheelId.toString());
        double radiusVolume = clamp(Math.pow(Math.max(radius, 0.1), 0.45), 0.60, 1.45);
        double radiusPitch = clamp(Math.pow(Math.max(radius, 0.1), -0.20), 0.82, 1.18);

        if (tuning == null) {
            return new ResolvedTuning(
                    radiusVolume,
                    radiusPitch,
                    radiusVolume,
                    clamp(Math.pow(Math.max(radius, 0.1), -0.10), 0.90, 1.10)
            );
        }

        return new ResolvedTuning(
                value(tuning.rollingVolume, radiusVolume),
                value(tuning.rollingPitch, radiusPitch),
                value(tuning.skiddingVolume, radiusVolume),
                value(tuning.skiddingPitch, clamp(Math.pow(Math.max(radius, 0.1), -0.10), 0.90, 1.10))
        );
    }

    private static TuningData.BlockTuning blockTuning(
            LoadedTuning loaded,
            BlockState state,
            ResourceLocation blockId
    ) {
        TuningData.BlockTuning exact = loaded.data.blocks.get(blockId.toString());
        if (exact != null) {
            return exact;
        }
        for (ResolvedBlockTag configuredTag : loaded.tags) {
            if (state.is(configuredTag.tag)) {
                return configuredTag.tuning;
            }
        }
        return null;
    }

    private static List<ResolvedBlockTag> compileTags(TuningData data) {
        List<ResolvedBlockTag> tags = new ArrayList<>(data.tags.size());
        for (Map.Entry<String, TuningData.BlockTuning> entry : data.tags.entrySet()) {
            ResourceLocation id = ResourceLocation.tryParse(entry.getKey());
            if (id == null) {
                throw new IllegalArgumentException("Invalid block tag id: " + entry.getKey());
            }
            tags.add(new ResolvedBlockTag(
                    TagKey.create(Registries.BLOCK, id),
                    entry.getValue()
            ));
        }
        return List.copyOf(tags);
    }

    private static ResolvedTuning fromChannels(
            TuningData.ChannelTuning rolling,
            TuningData.ChannelTuning skidding
    ) {
        return new ResolvedTuning(
                channelVolume(rolling),
                channelPitch(rolling),
                channelVolume(skidding),
                channelPitch(skidding)
        );
    }

    private static double channelVolume(TuningData.ChannelTuning channel) {
        return channel == null ? 1.0 : value(channel.volume, 1.0);
    }

    private static double channelPitch(TuningData.ChannelTuning channel) {
        return channel == null ? 1.0 : value(channel.pitch, 1.0);
    }

    private static double value(Double candidate, double fallback) {
        return candidate == null ? fallback : candidate;
    }

    private static void ensureFileExists() throws IOException {
        if (Files.isRegularFile(PATH)) {
            return;
        }

        Files.createDirectories(PATH.getParent());
        try (InputStream defaults = TuningManager.class.getResourceAsStream(
                "/assets/rollingtones/default_tuning.json"
        )) {
            if (defaults == null) {
                throw new IOException("Bundled default_tuning.json is missing");
            }
            Files.copy(defaults, PATH, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static void validate(TuningData data) {
        if (data == null) {
            throw new IllegalArgumentException("The tuning file is empty");
        }
        if (data.format != 1) {
            throw new IllegalArgumentException("Unsupported tuning format " + data.format);
        }
        if (data.surfaces == null || data.blocks == null || data.tags == null || data.wheels == null) {
            throw new IllegalArgumentException("surfaces, blocks, tags, and wheels must be JSON objects");
        }

        for (Map.Entry<String, TuningData.SurfaceTuning> entry : data.surfaces.entrySet()) {
            SurfaceType.byConfigName(entry.getKey());
            if (entry.getValue() == null) {
                throw new IllegalArgumentException("surface " + entry.getKey() + " may not be null");
            }
            validateChannels(
                    "surface " + entry.getKey(),
                    entry.getValue().rolling,
                    entry.getValue().skidding
            );
        }
        for (Map.Entry<String, TuningData.BlockTuning> entry : data.blocks.entrySet()) {
            validateBlockTuning("block", entry.getKey(), entry.getValue());
        }
        for (Map.Entry<String, TuningData.BlockTuning> entry : data.tags.entrySet()) {
            validateBlockTuning("block tag", entry.getKey(), entry.getValue());
        }
        for (Map.Entry<String, TuningData.WheelTuning> entry : data.wheels.entrySet()) {
            validateId("wheel", entry.getKey());
            if (entry.getValue() == null) {
                throw new IllegalArgumentException("wheel " + entry.getKey() + " may not be null");
            }
            validateMultiplier("wheel " + entry.getKey() + " rollingVolume", entry.getValue().rollingVolume, 0.0, 8.0);
            validateMultiplier("wheel " + entry.getKey() + " rollingPitch", entry.getValue().rollingPitch, 0.25, 4.0);
            validateMultiplier("wheel " + entry.getKey() + " skiddingVolume", entry.getValue().skiddingVolume, 0.0, 8.0);
            validateMultiplier("wheel " + entry.getKey() + " skiddingPitch", entry.getValue().skiddingPitch, 0.25, 4.0);
        }
    }

    private static void validateBlockTuning(
            String kind,
            String id,
            TuningData.BlockTuning tuning
    ) {
        validateId(kind, id);
        if (tuning == null) {
            throw new IllegalArgumentException(kind + " " + id + " may not be null");
        }
        if (tuning.surface != null) {
            SurfaceType.byConfigName(tuning.surface);
        }
        validateChannels(kind + " " + id, tuning.rolling, tuning.skidding);
    }

    private static void validateChannels(
            String owner,
            TuningData.ChannelTuning rolling,
            TuningData.ChannelTuning skidding
    ) {
        validateChannel(owner + " rolling", rolling);
        validateChannel(owner + " skidding", skidding);
    }

    private static void validateChannel(String owner, TuningData.ChannelTuning channel) {
        if (channel == null) {
            return;
        }
        validateMultiplier(owner + " volume", channel.volume, 0.0, 8.0);
        validateMultiplier(owner + " pitch", channel.pitch, 0.25, 4.0);
    }

    private static void validateMultiplier(
            String name,
            Double value,
            double minimum,
            double maximum
    ) {
        if (value == null) {
            return;
        }
        if (!Double.isFinite(value) || value < minimum || value > maximum) {
            throw new IllegalArgumentException(
                    name + " must be between " + minimum + " and " + maximum
            );
        }
    }

    private static void validateId(String kind, String id) {
        if (ResourceLocation.tryParse(id) == null) {
            throw new IllegalArgumentException("Invalid " + kind + " id: " + id);
        }
    }

    private static double clamp(double value, double minimum, double maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }

    public record ReloadResult(boolean success, String message) {
    }

    private record LoadedTuning(TuningData data, List<ResolvedBlockTag> tags) {
    }

    private record ResolvedBlockTag(TagKey<Block> tag, TuningData.BlockTuning tuning) {
    }
}
