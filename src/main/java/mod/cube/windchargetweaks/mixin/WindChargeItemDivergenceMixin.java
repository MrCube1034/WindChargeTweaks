package mod.cube.windchargetweaks.mixin;

import mod.cube.windchargetweaks.config.ModConfig;
import net.minecraft.world.item.WindChargeItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(WindChargeItem.class)
public class WindChargeItemDivergenceMixin {

    @ModifyConstant(
            method = "asProjectile",
            constant = @Constant(doubleValue = 0.11485000000000001)
    )
    private double modifyBetterWindChargeDivergence(double original) {
        return ModConfig.get().WindChargeDivergence;
    }
}
