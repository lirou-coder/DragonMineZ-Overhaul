// Default tuning values for Saiyan Zenkai stat growth after surviving near-death damage.
package com.dmzrevamp.config.racial;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SaiyanRpgRacialConfig {
    public Map<String, String> _comments = createComments();
    public double activationHealthThreshold = 0.25D;
    public int maxStacks = 24;
    public int deathPreventionMaxStacks = 48;
    public double statBonusPerStack = 0.005D;
    public int cooldownSeconds = 900;
    public double zenkaiDecayPerUse = 0.05D;
    public int maxZenkais = 10;
    public double maxZenkaiReleaseBonus = 0.15D;
    public double friendlyFistStackMultiplier = 0.5D;
    public boolean shadowDummyGiveZenkai = false;
    public boolean shadowDummyFriendlyFist = true;
    public double maxBonusBaseStatRatio = 1.0D;
    public List<String> boostedStats = new ArrayList<>(List.of("STR", "SKP", "RES", "VIT", "PWR", "ENE"));

    // Adds human-readable notes to the generated JSON without affecting gameplay values.
    public static Map<String, String> createComments() {
        Map<String, String> comments = new LinkedHashMap<>();
        comments.put("activationHealthThreshold", "HP ratio where Zenkai tracking starts. 0.25 = 25% HP or lower.");
        comments.put("maxStacks", "Maximum stacks gained from normal near-death damage.");
        comments.put("deathPreventionMaxStacks", "Maximum stacks when lethal damage is survived by death prevention.");
        comments.put("statBonusPerStack", "Flat stat gain ratio per stack. 0.005 = +0.5% of the current raw stat per stack.");
        comments.put("cooldownSeconds", "Cooldown after a Zenkai is awarded.");
        comments.put("zenkaiDecayPerUse", "Each successful Zenkai loses this ratio of its boost per previous Zenkai. 0.05 = 5% less per use.");
        comments.put("maxZenkais", "Overrides the amount of usable Zenkais. Default: 10. Set 0 to use the automatic limit from zenkaiDecayPerUse. Invalid negative or above-decay values are treated as 0.");
        comments.put("maxZenkaiReleaseBonus", "Maximum additive release gained progressively from Zenkais. 0.15 means +15 release points at the final usable Zenkai.");
        comments.put("friendlyFistStackMultiplier", "Stack multiplier when damage came from a player with Friendly Fist active.");
        comments.put("shadowDummyGiveZenkai", "Whether damage caused by a DragonMineZ Shadow Dummy can contribute to Zenkai.");
        comments.put("shadowDummyFriendlyFist", "When Shadow Dummy Zenkai is enabled, treats its damage like Friendly Fist damage and applies friendlyFistStackMultiplier.");
        comments.put("maxBonusBaseStatRatio", "Maximum permanent Zenkai bonus per stat compared to the player's untransformed base stat. 1.0 caps total bonus at 100% of that base stat; 0 removes the cap.");
        comments.put("boostedStats", "DMZ stats affected by Zenkai permanent bonuses. RES is split into equal DEF and STM bonuses.");
        return comments;
    }
}
