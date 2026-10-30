package com.dmzrevamp.mixin.client;

import com.dragonminez.client.model.DMZPlayerModel;
import com.dragonminez.client.render.DMZRendererCache;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DMZPlayerModel.class)
public abstract class DMZPlayerModelAnimationResourceMixin {
    @Unique
    private static final ResourceLocation DMZ_PLAYER_MOVEMENT_ANIM = ResourceLocation.fromNamespaceAndPath("dragonminez", "animations/entity/races/movement.animation.json");
    @Unique
    private static final ResourceLocation[] DMZREVAMP_PLAYER_ANIM_FALLBACKS = new ResourceLocation[]{
            ResourceLocation.fromNamespaceAndPath("dragonminez", "animations/entity/races/combat.animation.json"),
            ResourceLocation.fromNamespaceAndPath("dragonminez", "animations/entity/races/ki.animation.json"),
            ResourceLocation.fromNamespaceAndPath("dragonminez", "animations/entity/races/transf.animation.json"),
            ResourceLocation.fromNamespaceAndPath("dragonminez", "animations/entity/races/skp.animation.json"),
            ResourceLocation.fromNamespaceAndPath("dragonminez", "animations/entity/races/evs.animation.json"),
            // DMZ 2.2 owns overlapping clips. Keep Overhaul-only clips reachable after
            // the current native resources so stale copies cannot replace updated poses.
            ResourceLocation.fromNamespaceAndPath("dmzrevamp", "animations/entity/races/combat.animation.json"),
            ResourceLocation.fromNamespaceAndPath("dmzrevamp", "animations/entity/races/ki.animation.json"),
            ResourceLocation.fromNamespaceAndPath("dmzrevamp", "animations/entity/races/namekregen.animation.json"),
            // Keep Overhaul-only movement clips available, but let DMZ's current base clips win.
            ResourceLocation.fromNamespaceAndPath("dmzrevamp", "animations/entity/races/movement.animation.json")
    };

    @Inject(method = "getAnimationResource(Lnet/minecraft/client/player/AbstractClientPlayer;)Lnet/minecraft/resources/ResourceLocation;", at = @At("HEAD"), cancellable = true, remap = false)
    private void dmzrevamp$useRevampPlayerAnimationResource(AbstractClientPlayer player, CallbackInfoReturnable<ResourceLocation> cir) {
        // DMZ's invader Puppet deliberately uses saga_base.animation.json, whose
        // fly/tail/fly_fast clips are not in the race movement animation set.
        if (player instanceof DMZRendererCache.NpcPuppet) return;
        cir.setReturnValue(DMZ_PLAYER_MOVEMENT_ANIM);
    }

    @Inject(method = "getAnimationResourceFallbacks(Lnet/minecraft/client/player/AbstractClientPlayer;)[Lnet/minecraft/resources/ResourceLocation;", at = @At("HEAD"), cancellable = true, remap = false)
    private void dmzrevamp$useRevampPlayerAnimationFallbacks(AbstractClientPlayer player, CallbackInfoReturnable<ResourceLocation[]> cir) {
        if (player instanceof DMZRendererCache.NpcPuppet) return;
        cir.setReturnValue(DMZREVAMP_PLAYER_ANIM_FALLBACKS);
    }
}
