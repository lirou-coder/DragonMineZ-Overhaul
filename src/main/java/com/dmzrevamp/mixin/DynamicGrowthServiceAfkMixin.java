package com.dmzrevamp.mixin;

import com.dmzrevamp.revamp.growth.DynamicGrowthAfkTracker;
import com.dragonminez.common.stats.StatsData;
import com.dragonminez.common.stats.extras.DynamicGrowthStat;
import com.dragonminez.server.dynamicgrowth.DynamicGrowthService;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = DynamicGrowthService.class, remap = false)
public abstract class DynamicGrowthServiceAfkMixin {
    @Inject(method = "award", at = @At("HEAD"), cancellable = true, remap = false)
    private static void dmzrevamp$blockGrowthWhileAfk(ServerPlayer player, StatsData data, DynamicGrowthStat stat,
                                                       double baseXp, LivingEntity target, CallbackInfo ci) {
        if (DynamicGrowthAfkTracker.shouldBlockGrowth(player)) ci.cancel();
    }
}
