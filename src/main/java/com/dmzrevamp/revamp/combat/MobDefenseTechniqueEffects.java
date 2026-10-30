package com.dmzrevamp.revamp.combat;

import com.dragonminez.common.combat.logic.player.TargetHelper;
import com.dmzrevamp.DmzRevampMod;
import com.dmzrevamp.entity.DmzRevampAttributes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.lang.reflect.Method;
import java.util.UUID;

/** Applies timed percentage effects directly to a mob's Overhaul mob_defense attribute. */
@Mod.EventBusSubscriber(modid = DmzRevampMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class MobDefenseTechniqueEffects {
    private static final UUID MODIFIER_ID = UUID.fromString("931c421b-44c4-4df4-a3cc-23a115c2940e");
    private static final String FACTOR_TAG = "dmzrevamp_mob_defense_tech_factor";
    private static final String UNTIL_TAG = "dmzrevamp_mob_defense_tech_until";
    private static final String LIVING_WORLD_MOD_ID = "dmzlivingworld";
    private static final String LIVING_WORLD_FIGHTER = "com.dmzlivingworld.entity.AmbientFighterEntity";
    private static final String LIVING_WORLD_BOND_MANAGER = "com.dmzlivingworld.world.LivingBondManager";

    private MobDefenseTechniqueEffects() {}

    public static boolean apply(LivingEntity target, double factor, int durationTicks) {
        if (target == null || target.level().isClientSide() || target instanceof Player
                || !Double.isFinite(factor) || factor == 0D || durationTicks <= 0) return false;
        AttributeInstance defense = target.getAttribute(DmzRevampAttributes.MOB_DEFENSE.get());
        if (defense == null) return false;

        CompoundTag persistent = target.getPersistentData();
        long now = target.level().getGameTime();
        long until = persistent.getLong(UNTIL_TAG);
        double previous = until > now ? persistent.getDouble(FACTOR_TAG) : 0D;
        double selected = Math.abs(factor) >= Math.abs(previous) ? factor : previous;
        long newUntil = now + durationTicks;
        persistent.putDouble(FACTOR_TAG, selected);
        persistent.putLong(UNTIL_TAG, Math.max(until, newUntil));
        replaceModifier(defense, selected);
        return true;
    }

    public static void tick(LivingEntity target) {
        if (target == null || target.level().isClientSide()) return;
        CompoundTag persistent = target.getPersistentData();
        if (!persistent.contains(UNTIL_TAG)) return;
        if (persistent.getLong(UNTIL_TAG) > target.level().getGameTime()) return;
        AttributeInstance defense = target.getAttribute(DmzRevampAttributes.MOB_DEFENSE.get());
        if (defense != null) defense.removeModifier(MODIFIER_ID);
        persistent.remove(FACTOR_TAG);
        persistent.remove(UNTIL_TAG);
    }

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        tick(event.getEntity());
    }

    public static boolean canApplyDebuff(Player caster, LivingEntity target) {
        if (caster == null || target == null) return false;
        return TargetHelper.getRelation(caster, target) != TargetHelper.Relation.FRIENDLY;
    }

    public static boolean canApplyFriendlyBuff(Player caster, LivingEntity target) {
        if (caster == null || target == null || target instanceof Enemy) return false;
        if (isLivingWorldEntity(target)) return isLivingWorldCompanion(caster, target);
        if (TargetHelper.getRelation(caster, target) == TargetHelper.Relation.HOSTILE) return false;
        return true;
    }

    private static boolean isLivingWorldEntity(Entity entity) {
        if (!ModList.get().isLoaded(LIVING_WORLD_MOD_ID)) return false;
        var id = net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getKey(entity.getType());
        return id != null && LIVING_WORLD_MOD_ID.equals(id.getNamespace());
    }

    private static boolean isLivingWorldCompanion(Player caster, LivingEntity target) {
        if (!(caster instanceof ServerPlayer serverPlayer)
                || !LIVING_WORLD_FIGHTER.equals(target.getClass().getName())) return false;
        try {
            Class<?> fighterClass = target.getClass();
            Class<?> managerClass = Class.forName(LIVING_WORLD_BOND_MANAGER, false, fighterClass.getClassLoader());
            Method method = managerClass.getMethod("isCompanion", ServerPlayer.class, fighterClass);
            return Boolean.TRUE.equals(method.invoke(null, serverPlayer, target));
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return false;
        }
    }

    private static void replaceModifier(AttributeInstance attribute, double factor) {
        attribute.removeModifier(MODIFIER_ID);
        attribute.addTransientModifier(new AttributeModifier(MODIFIER_ID,
                "Overhaul technique defense effect", factor, AttributeModifier.Operation.MULTIPLY_TOTAL));
    }
}
