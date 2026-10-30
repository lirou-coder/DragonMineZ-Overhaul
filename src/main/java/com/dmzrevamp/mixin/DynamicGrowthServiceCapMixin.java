package com.dmzrevamp.mixin;

import com.dmzrevamp.config.DmzRevampConfig;
import com.dragonminez.server.dynamicgrowth.DynamicGrowthService;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = DynamicGrowthService.class, remap = false)
public abstract class DynamicGrowthServiceCapMixin {
    @Redirect(
            method = "addPracticeXp",
            at = @At(value = "INVOKE", target = "Ljava/lang/Math;min(DD)D"),
            remap = false
    )
    private static double dmzrevamp$optionallyRemovePerAwardCap(double xp, double tenPercentCap) {
        return DmzRevampConfig.DISABLE_DYNAMIC_GROWTH_CAP.get() ? xp : Math.min(xp, tenPercentCap);
    }
}
