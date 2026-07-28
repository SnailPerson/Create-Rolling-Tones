package dev.mrmulle.rollingtones.mixin;

import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(
        targets = "dev.ryanhcode.offroad.content.blocks.wheel_mount.WheelMountBlockEntity$TerrainCastResult",
        remap = false
)
public interface TerrainCastResultAccessor {
    @Accessor(value = "minInteractingBlock", remap = false)
    BlockPos rollingtones$getMinInteractingBlock();
}
