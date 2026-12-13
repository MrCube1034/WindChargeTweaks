package mod.cube.windchargetweaks.mixin;

import mod.cube.windchargetweaks.config.ModConfig;
import net.minecraft.world.item.EnderpearlItem;
import net.minecraft.world.item.WindChargeItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
@Mixin(EnderpearlItem.class)
public class PearlItemDivergenceMixin {

    @ModifyConstant(
            method = "use",
            constant = @Constant(floatValue = 1.0f)
    )
    private float modifyBetterPearlDivergence(float original) {
        return ModConfig.get().PearlDivergence;
    }
}
