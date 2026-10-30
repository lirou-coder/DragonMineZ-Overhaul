package com.dmzrevamp.revamp.growth;

import com.dmzrevamp.config.DmzRevampConfig;
import com.dragonminez.common.training.MinigameSessionManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import com.dmzrevamp.DmzRevampMod;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.UUID;

/** Server-authoritative inactivity tracking based only on explicit client input packets. */
@Mod.EventBusSubscriber(modid = DmzRevampMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class DynamicGrowthAfkTracker {
    private static final String LAST_INPUT_TAG = "dmzrevamp_dynamic_growth_last_input_ms";
    private static final Field MINIGAME_SESSIONS = findMinigameSessionsField();

    private DynamicGrowthAfkTracker() {}

    public static void recordInput(ServerPlayer player) {
        if (player != null) player.getPersistentData().putLong(LAST_INPUT_TAG, System.currentTimeMillis());
    }

    public static boolean shouldBlockGrowth(ServerPlayer player) {
        if (player == null || !DmzRevampConfig.DYNAMIC_GROWTH_ANTI_AFK_ENABLED.get() || isInTrainingMinigame(player)) {
            return false;
        }
        long now = System.currentTimeMillis();
        long lastInput = player.getPersistentData().getLong(LAST_INPUT_TAG);
        if (lastInput <= 0L) {
            player.getPersistentData().putLong(LAST_INPUT_TAG, now);
            return false;
        }
        long timeoutMs = DmzRevampConfig.DYNAMIC_GROWTH_ANTI_AFK_TIMEOUT_SECONDS.get() * 1000L;
        return now - lastInput >= timeoutMs;
    }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) recordInput(player);
    }

    private static boolean isInTrainingMinigame(ServerPlayer player) {
        if (MINIGAME_SESSIONS == null) return false;
        try {
            Object value = MINIGAME_SESSIONS.get(null);
            return value instanceof Map<?, ?> sessions && sessions.containsKey(player.getUUID());
        } catch (IllegalAccessException ignored) {
            return false;
        }
    }

    private static Field findMinigameSessionsField() {
        try {
            Field field = MinigameSessionManager.class.getDeclaredField("SESSIONS");
            field.setAccessible(true);
            return field;
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return null;
        }
    }
}
