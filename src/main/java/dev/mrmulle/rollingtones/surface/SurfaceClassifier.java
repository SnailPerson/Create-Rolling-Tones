package dev.mrmulle.rollingtones.surface;

import dev.mrmulle.rollingtones.config.TuningManager;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;

public final class SurfaceClassifier {
    private static final Set<SoundType> FOLIAGE_SOUNDS = Set.of(
            SoundType.LILY_PAD,
            SoundType.VINE,
            SoundType.WEEPING_VINES,
            SoundType.TWISTING_VINES,
            SoundType.CAVE_VINES,
            SoundType.SWEET_BERRY_BUSH,
            SoundType.AZALEA,
            SoundType.FLOWERING_AZALEA,
            SoundType.CHERRY_LEAVES,
            SoundType.WART_BLOCK
    );
    private static final Set<SoundType> GRASS_SOUNDS = Set.of(
            SoundType.GRASS,
            SoundType.WET_GRASS,
            SoundType.MOSS,
            SoundType.MOSS_CARPET
    );
    private static final Set<SoundType> CLAY_SOUNDS = Set.of(
            SoundType.SLIME_BLOCK,
            SoundType.HONEY_BLOCK,
            SoundType.MUD,
            SoundType.MUDDY_MANGROVE_ROOTS,
            SoundType.SPONGE,
            SoundType.WET_SPONGE,
            SoundType.WOOL
    );
    private static final Set<SoundType> DIRTLIKE_SOUNDS = Set.of(
            SoundType.NYLIUM,
            SoundType.SOUL_SOIL,
            SoundType.NETHERRACK,
            SoundType.SCULK,
            SoundType.SCULK_CATALYST,
            SoundType.SCULK_SENSOR,
            SoundType.SCULK_SHRIEKER,
            SoundType.SCULK_VEIN
    );
    private static final Set<SoundType> METAL_SOUNDS = Set.of(
            SoundType.METAL,
            SoundType.ANVIL,
            SoundType.LANTERN,
            SoundType.NETHERITE_BLOCK,
            SoundType.ANCIENT_DEBRIS,
            SoundType.LODESTONE,
            SoundType.CHAIN,
            SoundType.COPPER,
            SoundType.COPPER_BULB,
            SoundType.COPPER_GRATE
    );

    private SurfaceClassifier() {
    }

    @SuppressWarnings("deprecation")
    public static SurfaceType classify(
            BlockState state,
            ResourceLocation blockId,
            boolean atWaterline
    ) {
        if (atWaterline) {
            return SurfaceType.WATER;
        }

        SurfaceType configured = TuningManager.blockSurfaceOverride(state, blockId);
        if (configured != null) {
            return configured;
        }

        String path = blockId.getPath();
        SoundType sound = state.getSoundType();

        if (state.is(BlockTags.ICE) || path.endsWith("_ice") || path.equals("ice")) {
            return SurfaceType.ICE;
        }
        if (state.is(BlockTags.SNOW) || sound == SoundType.SNOW || sound == SoundType.POWDER_SNOW) {
            return SurfaceType.SNOW;
        }
        if (state.is(BlockTags.LEAVES) || path.contains("leaves") || FOLIAGE_SOUNDS.contains(sound)) {
            return SurfaceType.LEAVES;
        }
        if (path.contains("grass") || GRASS_SOUNDS.contains(sound)) {
            return SurfaceType.GRASS;
        }
        if (path.contains("clay") || path.contains("slime") || path.contains("honey")
                || path.equals("mud") || CLAY_SOUNDS.contains(sound)) {
            return SurfaceType.CLAY;
        }
        if (path.contains("gravel") || sound == SoundType.GRAVEL) {
            return SurfaceType.GRAVEL;
        }
        if (state.is(BlockTags.SAND) || sound == SoundType.SAND || sound == SoundType.SOUL_SAND) {
            return SurfaceType.SAND;
        }
        if (state.is(BlockTags.DIRT)
                || path.contains("dirt")
                || path.contains("podzol")
                || path.contains("mycelium")
                || path.contains("farmland")) {
            return SurfaceType.DIRT;
        }
        if (DIRTLIKE_SOUNDS.contains(sound)
                || path.contains("soil")
                || path.contains("nylium")
                || path.contains("sculk")) {
            return SurfaceType.DIRTLIKE;
        }
        if (METAL_SOUNDS.contains(sound) || looksMetallic(path)) {
            return SurfaceType.METAL;
        }

        // There is deliberately no hard-surface rolling event yet. This keeps
        // stone, wood, glass, concrete, and other firm blocks silent while
        // still allowing the requested groundskid_stone drift loop.
        if (!state.isAir()) {
            return SurfaceType.HARD;
        }
        return SurfaceType.UNKNOWN;
    }

    private static boolean looksMetallic(String path) {
        String tokens = "_" + path + "_";
        return hasToken(tokens, "iron")
                || hasToken(tokens, "copper")
                || hasToken(tokens, "gold")
                || hasToken(tokens, "netherite")
                || hasToken(tokens, "diamond")
                || hasToken(tokens, "metal")
                || hasToken(tokens, "steel")
                || hasToken(tokens, "brass")
                || hasToken(tokens, "zinc")
                || hasToken(tokens, "aluminum")
                || hasToken(tokens, "aluminium")
                || hasToken(tokens, "tin")
                || hasToken(tokens, "bronze");
    }

    private static boolean hasToken(String paddedPath, String token) {
        return paddedPath.contains("_" + token + "_");
    }
}
