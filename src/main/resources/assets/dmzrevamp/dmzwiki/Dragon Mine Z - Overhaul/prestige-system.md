# Prestige System

Prestige is Dragon Mine Z: Overhaul's rebirth system. Completing the Prestige saga unlocks it; no level or stat cap is required. Prestige restarts part of a character's progression while granting permanent growth.

The system only operates while the Overhaul leveling system is enabled. If the separate **DMZ Prestige addon** is installed, Overhaul Prestige is automatically disabled to prevent the two systems from controlling the same progression.

## Unlocking Prestige

To make the Prestige button appear, you must:

- Complete the Prestige saga.

The button appears in the Statistics page. Confirming is not allowed while you are in a Dragon Mine Z party, so leave the party first.

## What Prestige grants

Every Prestige count permanently increases configurable parts of your progression:

- Race and class stat scaling
- General TP gain
- Transformation mastery gain
- Story quest rewards

Enemies created by story quests also gain configurable HP, Melee Damage, and Ki Damage. This increase stacks with the selected story difficulty, so later journeys are more rewarding and more dangerous.

The Statistics page shows your current Prestige count. Its tooltip displays the active scale, mastery, and saga difficulty multipliers. Prestige also appears as its own source in the TP multiplier breakdown.

## What is reset

The rebirth always returns base attributes to the merged starting values of your [[Race and Class]]. Before the reset, the sum of the six attributes above their starting values is multiplied by `statPercentageConvertOnPrestige` (default 0.1); the result is granted as Attribute Points. The default also removes ordinary stat bonuses, removes non-passive skills, resets forms and form mastery, clears TP and Dynamic Growth, sets Release to zero, and restarts story progress and difficulty selection.

Race and class passive skills are preserved as part of the character's identity, while racial progression such as accumulated racial bonuses is reset.

Server owners can configure whether skills, forms, bonuses, and quests are preserved, as well as the percentage of distributed attributes converted to Attribute Points. Prestige no longer changes the configured level or attribute maximum.

Prestige is permanent character progression. Read the confirmation screen carefully before accepting.
