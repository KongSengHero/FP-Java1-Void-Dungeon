package fighting;

import player.Skill;

// The Void Dragon. It warns one turn before Flame Breath, and gets stronger below half HP.
public class Boss extends Enemy {
    private int turnsSinceBreath = 0;
    public boolean enraged;   // true once below half HP: hits harder and breathes more often
    public boolean heavyNext; // true = Flame Breath comes next turn (the screen shows a warning)

    public Boss() {
        super("Void Dragon", 440, 35, 20, 400, 300);
        swing = 0.20;
    }

    // Flame Breath if it was announced last turn, otherwise a normal attack (or a guard, 20% of the time).
    @Override
    public int act(Fighter target) {
        int damage;
        if (heavyNext) {
            turnsSinceBreath = 0;
            move = "breath";
            damage = target.takeDamage(Skill.FLAME_BREATH.damage(this));
        } else {
            turnsSinceBreath++;
            damage = Dice.chance(20) ? guard() : hit(target);
        }

        if (!enraged && hp * 2 <= maxHp) {
            enraged = true;
            attack += 6;
        }

        // Flame Breath comes every 3rd turn, or every 2nd turn when enraged. heavyNext is the warning.
        int turnsNeeded = enraged ? 2 : 3;
        heavyNext = turnsSinceBreath + 1 >= turnsNeeded;
        return damage;
    }
}
