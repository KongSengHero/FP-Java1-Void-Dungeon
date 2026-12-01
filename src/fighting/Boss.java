package fighting;

import player.Skill;

public class Boss extends Enemy {
    private int turnsSinceBreath = 0;

    public Boss() {
        // Create the Void Dragon with 520 HP, 40 attack, and 20 defense.
        // It also rewards the player with 400 XP and 300 gold.
        super("Void Dragon", 520, 40, 20, 400, 300);

        // Set the boss's chance to guard to 20%.
        swing = 0.20;
    }

    // Normal turn, or Flame Breath when it is ready. Returns the damage dealt.
    public int act(Fighter target) {
        int damage;

        // Check if Flame Breath was announced on the previous turn.
        if (heavyNext) {
            // Reset the breath counter after using Flame Breath.
            turnsSinceBreath = 0;

            // Set the current move to breath.
            move = "breath";

            // Calculate Flame Breath damage and apply it to the target.
            damage = target.takeDamage(Skill.FLAME_BREATH.damage(this));

        } else {
            // Count how many turns have passed since the last Flame Breath.
            turnsSinceBreath++;

            // Give the boss a 20% chance to guard instead of attacking.
            if (Dice.chance(20)) {
                damage = guard();
            } else {
                // If it does not guard, perform a normal attack.
                damage = hit(target);
            }
        }

        // Check whether the boss's HP has reached half or below.
        if (!enraged && hp * 2 <= maxHp) {
            // Activate Enrage mode only once.
            enraged = true;

            // Increase the boss's attack power by 6.
            attack += 6;
        }

        // Determine how often the boss uses Flame Breath.
        // Normal mode: every 3rd turn.
        // Enraged mode: every 2nd turn.
        int turnsNeeded = enraged ? 2 : 3;

        // Warn the player one turn before Flame Breath is used.
        // heavyNext becomes true when the next turn will be Flame Breath.
        heavyNext = turnsSinceBreath + 1 >= turnsNeeded;

        // Return the damage dealt during this turn.
        return damage;
    }
}
