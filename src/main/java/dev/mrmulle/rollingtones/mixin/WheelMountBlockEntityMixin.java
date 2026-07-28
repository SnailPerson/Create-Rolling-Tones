package dev.mrmulle.rollingtones.mixin;

import dev.mrmulle.rollingtones.sound.WheelObservation;
import dev.mrmulle.rollingtones.sound.WheelSoundController;
import dev.mrmulle.rollingtones.surface.SurfaceClassifier;
import dev.mrmulle.rollingtones.surface.SurfaceType;
import dev.mrmulle.rollingtones.surface.WheelImmersion;
import dev.ryanhcode.offroad.content.components.TireLike;
import dev.ryanhcode.offroad.index.OffroadDataComponents;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.companion.math.JOMLConversion;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
        targets = "dev.ryanhcode.offroad.content.blocks.wheel_mount.WheelMountBlockEntity",
        remap = false
)
public abstract class WheelMountBlockEntityMixin extends BlockEntity {
    protected WheelMountBlockEntityMixin(
            BlockEntityType<?> type,
            BlockPos position,
            BlockState state
    ) {
        super(type, position, state);
    }

    @Shadow
    private boolean liftedUp;

    @Shadow
    private double angularVelocity;

    @Shadow
    private double chasingYaw;

    @Shadow
    private double extension;

    @Shadow
    public abstract ItemStack getHeldItem();

    @Unique
    private WheelSoundController rollingtones$controller;

    @Unique
    private BlockPos rollingtones$contactBlock;

    @Inject(method = "tick", at = @At("HEAD"), remap = false)
    private void rollingtones$beginWheelTick(CallbackInfo callback) {
        rollingtones$contactBlock = null;
    }

    @Inject(
            method = "computeMaxExtensionToTerrain",
            at = @At("RETURN"),
            remap = false
    )
    private void rollingtones$captureContact(CallbackInfoReturnable<?> callback) {
        Object result = callback.getReturnValue();
        if (result instanceof TerrainCastResultAccessor accessor) {
            rollingtones$contactBlock = accessor.rollingtones$getMinInteractingBlock();
        }
    }

    @Inject(method = "tick", at = @At("RETURN"), remap = false)
    private void rollingtones$updateWheelSound(CallbackInfo callback) {
        Level level = getLevel();
        if (level == null || !level.isClientSide()) {
            return;
        }

        if (rollingtones$controller == null) {
            rollingtones$controller = new WheelSoundController();
        }

        ItemStack item = getHeldItem();
        TireLike tire = item.get(OffroadDataComponents.TIRE);
        SubLevel subLevel = Sable.HELPER.getContaining(this);
        if (tire == null || subLevel == null || liftedUp || rollingtones$contactBlock == null) {
            rollingtones$controller.silence();
            return;
        }

        Direction facing = getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING);
        Vec3 localWheelPosition = getBlockPos()
                .relative(facing)
                .getCenter()
                .add(0.0, -extension, 0.0);
        Vec3 worldWheelPosition = subLevel.logicalPose().transformPosition(localWheelPosition);

        Vector3d velocity = Sable.HELPER.getVelocity(
                level,
                JOMLConversion.atCenterOf(getBlockPos().relative(facing))
        );
        Vector3d localVelocity = subLevel.logicalPose()
                .transformNormalInverse(velocity)
                .div(20.0);

        Direction.Axis axleAxis = facing.getAxis();
        Vec3i axleNormal = Direction.get(Direction.AxisDirection.POSITIVE, axleAxis).getNormal();
        Vector3d lateralAxis = new Vector3d(
                axleNormal.getX(),
                axleNormal.getY(),
                axleNormal.getZ()
        ).rotateY(chasingYaw);
        Vector3d forwardAxis = new Vector3d(
                axleNormal.getZ(),
                0.0,
                axleNormal.getX()
        ).rotateY(chasingYaw);

        double forwardSpeed = Math.abs(localVelocity.dot(forwardAxis));
        double spinSurfaceSpeed = Math.abs(angularVelocity * tire.radius());
        double rollingSpeed = Math.max(forwardSpeed, spinSurfaceSpeed);
        double lateralSpeed = Math.abs(localVelocity.dot(lateralAxis));

        BlockState contactState = level.getBlockState(rollingtones$contactBlock);
        ResourceLocation blockId = BuiltInRegistries.BLOCK.getKey(contactState.getBlock());
        ResourceLocation wheelId = BuiltInRegistries.ITEM.getKey(item.getItem());
        WheelImmersion immersion = rollingtones$getImmersion(worldWheelPosition, tire.radius());
        if (immersion == WheelImmersion.SUBMERGED) {
            rollingtones$controller.silence();
            return;
        }
        SurfaceType surface = SurfaceClassifier.classify(
                contactState,
                blockId,
                immersion == WheelImmersion.WATERLINE
        );

        rollingtones$controller.update(new WheelObservation(
                surface,
                contactState,
                blockId,
                wheelId,
                tire.radius(),
                rollingSpeed,
                lateralSpeed,
                worldWheelPosition,
                level.getGameTime()
        ));
    }

    @Unique
    private static WheelImmersion rollingtones$getImmersion(
            Vec3 wheelCenter,
            float radius
    ) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return WheelImmersion.DRY;
        }

        Vec3 lowerSample = wheelCenter.add(0.0, -radius * 0.35, 0.0);
        Vec3 upperSample = wheelCenter.add(0.0, radius * 0.70, 0.0);
        boolean lowerInWater = rollingtones$isPointInWater(level, lowerSample);
        boolean upperInWater = rollingtones$isPointInWater(level, upperSample);

        if (upperInWater) {
            return WheelImmersion.SUBMERGED;
        }
        return lowerInWater ? WheelImmersion.WATERLINE : WheelImmersion.DRY;
    }

    @Unique
    private static boolean rollingtones$isPointInWater(ClientLevel level, Vec3 sample) {
        BlockPos blockPosition = BlockPos.containing(sample);
        FluidState fluid = level.getFluidState(blockPosition);
        if (!fluid.is(FluidTags.WATER)) {
            return false;
        }
        double surfaceY = blockPosition.getY() + fluid.getHeight(level, blockPosition);
        return sample.y < surfaceY;
    }
}
