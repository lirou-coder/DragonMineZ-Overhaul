package com.dmzrevamp.mixin;

import com.dmzrevamp.config.LevelingRevampConfig;
import com.dmzrevamp.revamp.DmzRevampHelper;
import com.dmzrevamp.revamp.prestige.PrestigeSystem;
import com.dragonminez.common.config.ConfigManager;
import com.dragonminez.common.stats.StatsData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(StatsData.class)
public abstract class StatsDataLevelingRevampMixin {
    @Redirect(
            method = "calculatePostMitigationDamage",
            at = @At(value = "INVOKE", target = "Lcom/dragonminez/common/stats/StatsData;getBaseDamageReduction(D)D"),
            remap = false,
            require = 0
    )
    private double dmzrevamp$applyCustomDefenseCurve(
            StatsData data,
            double baseDefense
    ) {
        double baseCap = ConfigManager.getCombatConfig().getBaseDamageReductionCap();
        if (!com.dmzrevamp.config.DmzRevampConfig.CUSTOM_DEFENSE_AND_SPEED_EFFECTS_CURVE.get()) {
            return data.getBaseDamageReduction(baseDefense);
        }
        // getFlatDefense is the effective pre-form defense value. Form/stack DEF
        // multipliers affect flat mitigation separately, not this curve's stat input.
        double defense = data.getFlatDefense();
        double unadjustedBaseDefense = data.getDefense() * Math.max(1.0, data.getTotalMultiplier("DEF"));
        if (unadjustedBaseDefense != 0D && Double.isFinite(unadjustedBaseDefense)) {
            // The DMZ call site passes baseDefense after guard-break decay and
            // armor penetration. Apply those same adjustments proportionally to
            // the pre-form value used by the Overhaul curve.
            defense *= baseDefense / unadjustedBaseDefense;
        }
        return DmzRevampHelper.getConfiguredDefenseStyleEffect(
                defense, DmzRevampHelper.getDefenseCurveReference(data), baseCap);
    }

    @Redirect(method = "getBaseDamageReduction", at = @At(value = "INVOKE", target = "Lcom/dragonminez/common/stats/StatsData;getConfiguredMaxValue()I"), remap = false)
    private int dmzrevamp$useAttributeMaximumForDefenseCurve(StatsData data) {
        if (!LevelingRevampConfig.levelsEnabled()) return data.getConfiguredMaxValue();
        var levels = LevelingRevampConfig.get().levelsAndAttributes;
        return levels.maxAttribute == -1 ? levels.maxLevel : levels.maxAttribute;
    }

    @Inject(method = "isMaxLevelValueInsteadOfStats", at = @At("HEAD"), cancellable = true, remap = false)
    private void dmzrevamp$selectOverhaulMaximumMode(CallbackInfoReturnable<Boolean> cir) {
        if (!LevelingRevampConfig.levelsEnabled()) return;
        cir.setReturnValue(LevelingRevampConfig.get().levelsAndAttributes.maxAttribute == -1);
    }

    @Inject(method = "getConfiguredMaxValue", at = @At("HEAD"), cancellable = true, remap = false)
    private void dmzrevamp$replaceDmzMaxValue(CallbackInfoReturnable<Integer> cir) {
        if (!LevelingRevampConfig.levelsEnabled()) return;
        cir.setReturnValue(PrestigeSystem.levelCap((StatsData) (Object) this));
    }

    @Inject(method = "getConfiguredMaxTotalStats", at = @At("HEAD"), cancellable = true, remap = false)
    private void dmzrevamp$replaceMaximumTotalStats(CallbackInfoReturnable<Integer> cir) {
        if (!LevelingRevampConfig.levelsEnabled()) return;
        cir.setReturnValue(PrestigeSystem.maxAssignableTotal((StatsData) (Object) this));
    }

    @Inject(method = "getMaxAllowedIncreaseForStat", at = @At("HEAD"), cancellable = true, remap = false)
    private void dmzrevamp$enforceLevelAndAttributeCaps(String stat, int requested, CallbackInfoReturnable<Integer> cir) {
        if (!LevelingRevampConfig.levelsEnabled()) return;
        StatsData data = (StatsData) (Object) this;
        int totalRemaining = Math.max(0, PrestigeSystem.maxAssignableTotal(data) - data.getStats().getTotalStats());
        int attributeMaximum = PrestigeSystem.effectiveMaximumAttribute(data);
        int attributeRemaining = attributeMaximum == Integer.MAX_VALUE
                ? Integer.MAX_VALUE
                : Math.max(0, attributeMaximum - data.getCurrentStatValue(stat));
        cir.setReturnValue(Math.max(0, Math.min(Math.max(0, requested), Math.min(totalRemaining, attributeRemaining))));
    }
}
