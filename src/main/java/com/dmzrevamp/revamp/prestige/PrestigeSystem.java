package com.dmzrevamp.revamp.prestige;

import com.dmzrevamp.config.LevelingRevampConfig;
import com.dmzrevamp.revamp.DmzRevampHelper;
import com.dragonminez.common.stats.StatsData;
import com.dragonminez.common.config.ConfigManager;

public final class PrestigeSystem {
    public static final String FINAL_PRESTIGE_QUEST = "prestige_saga:3";

    private PrestigeSystem() {
    }

    public static int count(StatsData data) {
        return data instanceof PrestigeDataAccess access ? access.dmzrevamp$getPrestigeCount() : 0;
    }

    public static void setCount(StatsData data, int count) {
        if (data instanceof PrestigeDataAccess access) access.dmzrevamp$setPrestigeCount(count);
    }

    public static int configuredLevelMaximum() {
        var config = LevelingRevampConfig.get();
        if (!config.levelsAndAttributes.enabled) return ConfigManager.getServerConfig().getGameplay().getMaxValue();
        return config.levelsAndAttributes.maxLevel;
    }

    public static int maximumAttribute() {
        var levels = LevelingRevampConfig.get().levelsAndAttributes;
        if (levels.maxAttribute >= 0) return levels.maxAttribute;
        long unboundedByAttribute = (long) levels.maxLevel * levels.levelUpPerPoints;
        return (int) Math.min(Integer.MAX_VALUE, Math.max(1L, unboundedByAttribute));
    }

    public static int attributeFormulaMaximum() {
        var levels = LevelingRevampConfig.get().levelsAndAttributes;
        if (levels.maxAttribute >= 0) return Math.max(1, levels.maxAttribute);
        long levelPointMaximum = (long) levels.maxLevel * levels.levelUpPerPoints;
        return (int) Math.min(Integer.MAX_VALUE, Math.max(1L, levelPointMaximum));
    }

    /** Returns the configured global per-attribute ceiling, if one is enabled. */
    public static int effectiveMaximumAttribute(StatsData data) {
        var levels = LevelingRevampConfig.get().levelsAndAttributes;
        if (levels.maxAttribute < 0) return Integer.MAX_VALUE;
        return levels.maxAttribute;
    }

    public static int movementFormulaMaximum() {
        var levels = LevelingRevampConfig.get().levelsAndAttributes;
        return Math.max(1, levels.maxLevel);
    }

    public static int maxAssignableTotal(StatsData data) {
        long initial = DmzRevampHelper.getInitialStatTotal(data);
        long earned = (long) Math.max(0, configuredLevelMaximum() - 1)
                * LevelingRevampConfig.get().levelsAndAttributes.levelUpPerPoints;
        return (int) Math.min(Integer.MAX_VALUE, initial + earned);
    }

    public static boolean canPrestige(StatsData data) {
        if (data instanceof PrestigeDataAccess access && access.dmzrevamp$isPrestigeEligibilityKnown()) {
            return access.dmzrevamp$isPrestigeEligible();
        }
        return canPrestigeAuthoritative(data);
    }

    public static boolean canPrestigeAuthoritative(StatsData data) {
        return LevelingRevampConfig.prestigeEnabled()
                && data.getPlayerQuestData().isQuestCompleted(FINAL_PRESTIGE_QUEST);
    }

    public static double scaleMultiplier(StatsData data) {
        if (!LevelingRevampConfig.prestigeEnabled()) return 1D;
        return 1D + count(data) * LevelingRevampConfig.get().Prestige.scaleBonusPerPrestige;
    }

    public static double tpMultiplier(StatsData data) {
        if (!LevelingRevampConfig.prestigeEnabled()) return 1D;
        return 1D + count(data) * LevelingRevampConfig.get().Prestige.TPBonusPerPrestige;
    }

    public static double masteryMultiplier(StatsData data) {
        if (!LevelingRevampConfig.prestigeEnabled()) return 1D;
        return 1D + count(data) * LevelingRevampConfig.get().Prestige.masteryBonusPerPrestige;
    }

    public static double storyRewardMultiplier(StatsData data) {
        if (!LevelingRevampConfig.prestigeEnabled()) return 1D;
        return 1D + count(data) * LevelingRevampConfig.get().Prestige.storyRewardBonusPerPrestige;
    }

    public static double storyDifficultyMultiplier(StatsData data) {
        if (!LevelingRevampConfig.prestigeEnabled()) return 1D;
        return 1D + count(data) * LevelingRevampConfig.get().Prestige.storyDifficultyIncreasePerPrestige;
    }

    public static double roundedDifficultyValue(double value) {
        if (!Double.isFinite(value)) return 1D;
        return Math.round(value * 100D) / 100D;
    }
}
