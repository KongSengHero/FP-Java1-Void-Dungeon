package fighting;

import java.util.Random;

// A normal enemy. The four kinds go from easy to hard: Skeleton, Cyclops, Blaze, Void Guardian.
public class Enemy extends Fighter {
    public static final int SKELETON = 0;
    public static final int CYCLOPS = 1;
    public static final int BLAZE = 2;
    public static final int VOID_GUARDIAN = 3;

    public int kind;
    public int xp, goldReward;
    public String move = ""; // what it did this turn: "hit", "guard", "heal" or "breath"

    // Name and damage swing of each kind, in the order of the numbers above.
    private static final String[] NAMES = { "Skeleton", "Cyclops", "Blaze", "Void Guardian" };
    private static final double[] SWING = { 0.15, 0.20, 0.25, 0.15 };

    // A fully custom enemy (used by the Boss).
    public Enemy(String name, int hp, int attack, int defense, int xp, int goldReward) {
        super(name, hp, attack, defense);
        this.xp = xp;
        this.goldReward = goldReward;
        this.critMult = 1.5;
    }

    // An enemy of the given kind; the farther the area from the start (distance),
    // the stronger it is.
    public Enemy(int kind, int distance, Random rnd) {
        this(NAMES[kind], 40 + 20 * distance + rnd.nextInt(6), 10 + 4 * distance, 3 + 2 * distance, 20 + 15 * distance, 5 + 13 * distance + rnd.nextInt(5));
        this.kind = kind;
        swing = SWING[kind];
        if (kind == VOID_GUARDIAN)
            baseCrit = 25;
    }

    // Picks a kind for an area: easy enemies near the start, harder ones farther
    // away (sometimes one step easier).
    public static Enemy create(int distance, Random rnd) {
        int kind = Math.min(3, distance / 2);
        if (kind > 0 && rnd.nextInt(3) == 0)
            kind = kind - 1;
        return new Enemy(kind, distance, rnd);
    }

    // The enemy takes its turn against the target. Returns the damage dealt.
    public int act(Fighter target) {
        if (kind == SKELETON && hp < maxHp / 2 && Dice.chance(20))
            return guard();
        if (kind == CYCLOPS && hp < maxHp * 0.4 && Dice.chance(40))
            return healSelf();
        if (kind == VOID_GUARDIAN && hp < maxHp * 0.4 && Dice.chance(25))
            return guard();
        return hit(target);
    }

    protected int hit(Fighter target) {
        move = "hit";
        return target.takeDamage(attackDamage());
    }

    // Skips the attack and takes less damage from the next hit.
    protected int guard() {
        move = "guard";
        guarding = true;
        return 0;
    }

    // Heals a fifth of its health and guards.
    private int healSelf() {
        move = "heal";
        heal(maxHp / 5);
        guarding = true;
        return 0;
    }
}
