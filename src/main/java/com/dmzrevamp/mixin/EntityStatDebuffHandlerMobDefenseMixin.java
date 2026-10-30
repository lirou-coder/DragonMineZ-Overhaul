package com.dmzrevamp.mixin;

import com.dmzrevamp.entity.DmzRevampAttributes;
import com.dragonminez.common.stats.character.EntityStatDebuffs;
import com.dragonminez.common.stats.character.SecondaryStatEffects;
import com.dragonminez.server.events.players.combat.EntityStatDebuffHandler;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Prevents DMZ's legacy DEF-vulnerability multiplier from stacking with mob_defense modifiers. */
@Mixin(value = EntityStatDebuffHandler.class, remap = false)
public abstract class EntityStatDebuffHandlerMobDefenseMixin {
    @Redirect(
            method = "onLivingHurt",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/dragonminez/common/stats/character/EntityStatDebuffs;getMultiplier(Lnet/minecraft/world/entity/LivingEntity;Ljava/lang/String;)D"
            ),
            remap = false
    )
    private static double dmzrevamp$disableLegacyDefenseVulnerability(LivingEntity entity, String stat) {
        if (SecondaryStatEffects.DEF.equalsIgnoreCase(stat)
                && entity.getAttribute(DmzRevampAttributes.MOB_DEFENSE.get()) != null) {
            return 1D;
        }
        return EntityStatDebuffs.getMultiplier(entity, stat);
    }
}
