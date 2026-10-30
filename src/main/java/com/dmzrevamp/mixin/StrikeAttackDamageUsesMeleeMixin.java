package com.dmzrevamp.mixin;

import com.dmzrevamp.revamp.strike.StrikeAttackComputationContext;
import com.dmzrevamp.config.DmzRevampConfig;
import com.dragonminez.common.stats.StatsData;
import com.dragonminez.server.events.players.combat.StrikeAttackHandler;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Marks the stable Strike Attack construction methods. The actual StatsData
 * substitution lives in StatsDataStrikeDamageUsesMeleeMixin, avoiding fragile
 * lambda$startStrike$N selectors.
 */
@Mixin(StrikeAttackHandler.class)
public abstract class StrikeAttackDamageUsesMeleeMixin {
    /**
     * Every native and custom Strike Attack damage calculation in this class
     * reads Strike Damage. Redirect all such reads so no attack variant is
     * missed, and apply the configurable global multiplier to the Melee base.
     */
    @Redirect(
            method = "*",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/dragonminez/common/stats/StatsData;getStrikeDamage()D"
            ),
            remap = false
    )
    private static double dmzrevamp$useMeleeDamageForStrikeAttacks(StatsData stats) {
        double multiplier = DmzRevampConfig.GLOBAL_STRIKE_DAMAGE_MULTIPLIER.get();
        if (!Double.isFinite(multiplier)) multiplier = 1.5D;
        return stats.getMeleeDamage() * Math.max(0D, multiplier);
    }

    @Inject(
            method = {
                    "startStrike",
                    "startTargetlessStrike",
                    "startSlam",
                    "startDimensionalPunch",
                    "startDimensionalSlash"
            },
            at = @At("HEAD"),
            remap = false
    )
    private static void dmzrevamp$beginStrikeDamageCalculation(CallbackInfo ci) {
        StrikeAttackComputationContext.enter();
    }

    @Inject(
            method = {
                    "startStrike",
                    "startTargetlessStrike",
                    "startSlam",
                    "startDimensionalPunch",
                    "startDimensionalSlash"
            },
            at = @At("RETURN"),
            remap = false
    )
    private static void dmzrevamp$finishStrikeDamageCalculation(CallbackInfo ci) {
        StrikeAttackComputationContext.exit();
    }
}
