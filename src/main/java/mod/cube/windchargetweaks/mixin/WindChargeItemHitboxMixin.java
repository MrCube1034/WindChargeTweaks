package mod.cube.windchargetweaks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import mod.cube.windchargetweaks.config.ModConfig;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.AbstractWindCharge;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.Predicate;

@Mixin(ProjectileUtil.class)
public abstract class WindChargeItemHitboxMixin {
    private static final double BASE_WIND_CHARGE_SIZE = 0.3125;

    @WrapOperation(
            method = "getEntityHitResult(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;F)Lnet/minecraft/world/phys/EntityHitResult;",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/Entity;getBoundingBox()Lnet/minecraft/world/phys/AABB;"
            )
    )
    private static AABB expandWindChargeHits(
            Entity candidate,
            Operation<AABB> original,
            Level level,
            Entity projectile,
            Vec3 start,
            Vec3 end,
            AABB searchBox,
            Predicate<Entity> filter,
            float margin
    ) {
        AABB box = original.call(candidate);
        if (projectile instanceof AbstractWindCharge || candidate instanceof AbstractWindCharge) {
            double multiplier = ModConfig.get().WindChargeHitboxMultiplier;
            double halfExtra = BASE_WIND_CHARGE_SIZE * (multiplier - 1.0) / 2.0;
            return halfExtra > 0.0 ? box.inflate(halfExtra) : box;
        }
        return box;
    }
}