package com.dmzrevamp.mixin;

import com.dmzrevamp.revamp.combat.MobDefenseTechniqueEffects;
import com.dragonminez.common.init.entities.ki.AbstractKiProjectile;
import com.dragonminez.common.passives.ClassPassives;
import com.dragonminez.common.stats.StatsData;
import com.dragonminez.common.stats.techniques.KiAttackData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractKiProjectile.class)
public abstract class AbstractKiProjectileMobDefenseEffectMixin {
    @Inject(method = "applySecondaryEffect", at = @At("HEAD"), cancellable = true, remap = false)
    private void dmzrevamp$applyMobDefenseEffect(Entity target, KiAttackData technique, StatsData casterStats, CallbackInfo ci) {
        if (!(target instanceof LivingEntity livingTarget) || target instanceof Player
                || technique == null || !technique.hasValidSecondaryEffect()
                || technique.getAffectedStat() != KiAttackData.AffectedStat.DEF) return;
        Entity owner = ((AbstractKiProjectile) (Object) this).getOwner();
        if (!(owner instanceof Player caster)) return;

        boolean buff = technique.getSecondaryEffectType() == KiAttackData.SecondaryEffectType.BUFF;
        if (buff ? !MobDefenseTechniqueEffects.canApplyFriendlyBuff(caster, livingTarget)
                : !MobDefenseTechniqueEffects.canApplyDebuff(caster, livingTarget)) {
            ci.cancel();
            return;
        }

        double magnitude = technique.getSecondaryIntensity() / 100D;
        double factor = buff ? magnitude : -magnitude;
        double durationMultiplier = ClassPassives.get(casterStats).secondaryDurationMultiplier(casterStats, technique);
        int duration = Math.max(1, (int) Math.round(technique.getSecondaryDuration() * 20D * durationMultiplier));
        if (MobDefenseTechniqueEffects.apply(livingTarget, factor, duration)) ci.cancel();
    }
}
