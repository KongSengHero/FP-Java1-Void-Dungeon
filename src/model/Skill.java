
package model;

public class Skill {
    //                                            name            mana  multiplier  bonus  defenseScale  swing
    public static final Skill SHIELD_SLAM   = new Skill("Shield Slam",   15, 1.0,  0, 2, 0.15);
    public static final Skill WHIRLWIND     = new Skill("Whirlwind",     25, 1.85, 0, 0, 0.15);
    public static final Skill FIREBALL      = new Skill("Fireball",      18, 1.75, 18, 0, 0.20);
    public static final Skill FROST_NOVA    = new Skill("Frost Nova",    16, 1.5,  12, 0, 0.10);
    public static final Skill SHADOW_STRIKE = new Skill("Shadow Strike", 22, 2.1,  0, 0, 0.15);
    public static final Skill POISON_DART   = new Skill("Poison Dart",   14, 1.3,  10, 0, 0.10);
    public static final Skill FLAME_BREATH  = new Skill("Flame Breath",  0,  1.75, 12, 0, 0.20);

    public String name;
    public int mana;           // Mana required to use the skill.
    public double multiplier;  // Multiplies the fighter's normal attack damage.
    public int bonus;          // Additional flat damage.
    public int defenseScale;   // Multiplies the fighter's defense and adds it to damage.
    public double swing;       // Random damage variation percentage.

    public Skill(String name, int mana, double multiplier, int bonus, int defenseScale, double swing) {
        // Store the skill's name.
        this.name = name;

        // Store how much mana the skill requires.
        this.mana = mana;

        // Store the attack damage multiplier.
        this.multiplier = multiplier;

        // Store the additional flat damage.
        this.bonus = bonus;

        // Store how much defense contributes to the skill's damage.
        this.defenseScale = defenseScale;

        // Store the percentage of random damage variation.
        this.swing = swing;
    }

    // Rolls the damage this skill deals when the given fighter uses it.
    public int damage(Fighter user) {

        // Get the fighter's normal attack damage and multiply it by the skill multiplier.
        // Math.round() rounds the result to the nearest whole number.
        int power = (int) Math.round(user.attackDamage() * multiplier);

        // Add the skill's bonus damage and the fighter's defense contribution.
        power = power + bonus + user.getDefense() * defenseScale;

        // Apply random damage variation based on the skill's swing percentage.
        // For example, a 15% swing means damage can vary by approximately +/-15%.
        return Dice.vary(power, swing);
    }

    // One line that explains the skill on the hero selection screen.
    public String info() {

        // Start the description with the attack multiplier.
        // Example: "1.85x attack roll"
        String text = multiplier + "x attack roll";

        // If the skill has bonus damage, add it to the description.
        // Example: " + 18 bonus damage"
        if (bonus > 0) {
            text = text + " + " + bonus + " bonus damage";
        }

        // If the skill uses the fighter's defense, describe that too.
        // Example: " + 2x DEF bonus"
        if (defenseScale > 0) {
            text = text + " + " + defenseScale + "x DEF bonus";
        }

        // Convert the swing value into a percentage and finish the description.
        // Example: " (final swing +/-15%)."
        return text + " (final swing +/-" + Math.round(swing * 100) + "%).";
    }

    // // ===== SELF-TEST (run this file's main method; you do not need to change anything below) =====

    // public static void main(String[] args) {
    //     System.out.println("=== Testing Skill.java (Member 3) ===");

    //     Skill f = Skill.FIREBALL;
    //     if (!f.name.equals("Fireball") || f.mana != 18 || f.multiplier != 1.75 || f.bonus != 18 || f.defenseScale != 0 || f.swing != 0.20) {
    //         throw new AssertionError("Constructor must store name, mana, multiplier, bonus, defenseScale and swing");
    //     }
    //     System.out.println("[PASS] Constructor stores every number");

    //     Fighter user = new Fighter("User", 100, 100, 10);
    //     for (int i = 0; i < 500; i++) {
    //         int d = Skill.WHIRLWIND.damage(user);
    //         if (d < 130 || d > 250) throw new AssertionError("Whirlwind with 100 attack should deal about 133 to 245, got " + d);
    //     }
    //     System.out.println("[PASS] Whirlwind damage stays in its range");

    //     Fighter weakTank = new Fighter("Tank", 100, 1, 50);
    //     for (int i = 0; i < 200; i++) {
    //         int d = Skill.SHIELD_SLAM.damage(weakTank);
    //         if (d < 80 || d > 125) throw new AssertionError("Shield Slam with 1 attack and 50 defense should deal about 85 to 115, got " + d);
    //     }
    //     System.out.println("[PASS] Shield Slam adds 2x the user's defense");

    //     Fighter noAttack = new Fighter("Zero", 100, 1, 0);
    //     for (int i = 0; i < 200; i++) {
    //         int d = Skill.FIREBALL.damage(noAttack);
    //         if (d < 14 || d > 26) throw new AssertionError("Fireball with 1 attack should deal about 15 to 25, got " + d);
    //     }
    //     System.out.println("[PASS] Fireball adds its flat bonus");

    //     if (!Skill.WHIRLWIND.info().equals("1.85x attack roll (final swing +/-15%).")) throw new AssertionError("Whirlwind info wrong: " + Skill.WHIRLWIND.info());
    //     if (!Skill.FIREBALL.info().equals("1.75x attack roll + 18 bonus damage (final swing +/-20%).")) throw new AssertionError("Fireball info wrong: " + Skill.FIREBALL.info());
    //     if (!Skill.SHIELD_SLAM.info().equals("1.0x attack roll + 2x DEF bonus (final swing +/-15%).")) throw new AssertionError("Shield Slam info wrong: " + Skill.SHIELD_SLAM.info());
    //     System.out.println("[PASS] info() text is correct");

    //     System.out.println("[SUCCESS] Skill self-test passed successfully!");
    // }
}
