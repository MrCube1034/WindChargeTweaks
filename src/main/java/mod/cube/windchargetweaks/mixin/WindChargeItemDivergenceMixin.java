package mod.cube.windchargetweaks.mixin;

import mod.cube.windchargetweaks.Windchargetweaks;
import mod.cube.windchargetweaks.config.ModConfig;
import net.minecraft.world.item.WindChargeItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(WindChargeItem.class)
public class WindChargeItemDivergenceMixin {

    @ModifyConstant(
            method = "use",
            constant = @Constant(floatValue = 1.0f)
    )
    private float modifyBetterWindChargeDivergence(float original) {
        return ModConfig.get().WindChargeDivergence;
    }
}
