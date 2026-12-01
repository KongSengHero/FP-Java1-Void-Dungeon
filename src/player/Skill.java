package player;

import fighting.Dice;
import fighting.Fighter;

public class Skill {
    // name mana multiplier bonus defenseScale swing
    public static final Skill SHIELD_SLAM = new Skill("Shield Slam", 15, 1.0, 0, 2, 0.15);
    public static final Skill WHIRLWIND = new Skill("Whirlwind", 25, 1.85, 0, 0, 0.15);
    public static final Skill FIREBALL = new Skill("Fireball", 18, 1.75, 18, 0, 0.20);
    public static final Skill FROST_NOVA = new Skill("Frost Nova", 16, 1.5, 12, 0, 0.10);
    public static final Skill SHADOW_STRIKE = new Skill("Shadow Strike", 22, 2.1, 0, 0, 0.15);
    public static final Skill POISON_DART = new Skill("Poison Dart", 14, 1.3, 10, 0, 0.10);
    public static final Skill FLAME_BREATH = new Skill("Flame Breath", 0, 1.75, 12, 0, 0.20);

    public String name;
    public int mana; // Mana required to use the skill.
    public double multiplier; // Multiplies the fighter's normal attack damage.
    public int bonus; // Additional flat damage.
    public int defenseScale; // Multiplies the fighter's defense and adds it to damage.
    public double swing; // Random damage variation percentage.

    public Skill(String name, int mana, double multiplier, int bonus, int defenseScale, double swing) {
        this.name = name;
        this.mana = mana;
        this.multiplier = multiplier;
        this.bonus = bonus;
        this.defenseScale = defenseScale;
        this.swing = swing;
    }

    // Rolls the damage this skill deals when the given fighter uses it.
    public int damage(Fighter user) {
        int power = (int) Math.round(user.attackDamage() * multiplier) + bonus + user.getDefense() * defenseScale;
        return Dice.vary(power, swing);
    }

    // One line that explains the skill, shown on the hero selection and help screens.
    // Example: "Fireball (18 MP): (1.75x ATK + 18 bonus damage) x (0.80 to 1.20)"
    public String info() {
        String text = multiplier + "x ATK";
        if (bonus > 0) {
            text = text + " + " + bonus + " bonus damage";
        }
        if (defenseScale > 0) {
            text = text + " + " + defenseScale + "x DEF";
        }

        // The final swing multiplies the whole total by a random number in this range.
        return name + " (" + mana + " MP): (" + text + ") x (" + String.format(java.util.Locale.ROOT, "%.2f to %.2f", 1 - swing, 1 + swing) + ")";
    }
}
