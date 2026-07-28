package dev.mrmulle.rollingtones.sound;

import dev.mrmulle.rollingtones.surface.SurfaceType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public record WheelObservation(
        SurfaceType surface,
        BlockState blockState,
        ResourceLocation blockId,
        ResourceLocation wheelId,
        float radius,
        double rollingSpeed,
        double lateralSpeed,
        Vec3 worldPosition,
        long gameTime
) {
}
