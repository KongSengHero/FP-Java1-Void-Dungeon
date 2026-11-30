
package model;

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

    // ===== SELF-TEST (run this file's main method; you do not need to change anything below) =====

    // public static void main(String[] args) {
    //     System.out.println("=== Testing Boss.java (Member 3) ===");

    //     Boss boss = new Boss();
    //     if (!boss.name.equals("Void Dragon") || boss.maxHp != 520 || boss.xp != 400 || boss.goldReward != 300) {
    //         throw new AssertionError("The boss should be the Void Dragon with 520 HP, 400 XP and 300 gold");
    //     }
    //     System.out.println("[PASS] The boss is the Void Dragon with 520 HP");

    //     Fighter target = new Fighter("Target", 1000000, 0, 0);
    //     if (boss.heavyNext) throw new AssertionError("no warning on turn 0");
    //     boss.act(target);
    //     if (boss.heavyNext) throw new AssertionError("no Flame Breath warning after the 1st turn");
    //     boss.act(target);
    //     if (!boss.heavyNext) throw new AssertionError("Flame Breath should be announced after the 2nd turn");
    //     int hpBefore = target.hp;
    //     int damage = boss.act(target);
    //     if (!boss.move.equals("breath") || damage <= 0 || target.hp != hpBefore - damage) {
    //         throw new AssertionError("the 3rd turn should be a Flame Breath (move \"breath\") that damages the target");
    //     }
    //     if (boss.heavyNext) throw new AssertionError("after a Flame Breath the warning must be off again");
    //     System.out.println("[PASS] Flame Breath is announced and then used");

    //     Boss angry = new Boss();
    //     angry.hp = angry.maxHp / 2;
    //     angry.act(target);
    //     if (!angry.enraged || angry.attack != 46) throw new AssertionError("at half HP the boss should enrage: enraged true, attack 46");
    //     if (!angry.heavyNext) throw new AssertionError("when enraged Flame Breath comes every 2nd turn (announced after the 1st)");
    //     System.out.println("[PASS] Enraged below half HP: +6 attack and Flame Breath comes sooner");

    //     System.out.println("[SUCCESS] Boss self-test passed successfully!");
    // }
}
