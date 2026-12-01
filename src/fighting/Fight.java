package fighting;

import player.Player;
import player.Skill;

// One fight between the player and one enemy. Each action plays a full round:
// the player acts, then the enemy answers (unless it died).
public class Fight {
    public final Player player;
    public final Enemy enemy;

    // Results of the last round, read by the fight screen.
    public int dealt, taken, healed, manaGained;
    public boolean crit, blocked;
    public String used = ""; // name of the skill used, or "" for a normal attack
    private int hpBefore, manaBefore;

    public Fight(Player player, Enemy enemy) {
        this.player = player;
        this.enemy = enemy;
        enemy.move = "";
    }

    // The fight ends when one side has no HP left.
    public boolean isOver() {
        return player.isDead() || enemy.isDead();
    }

    public void attack() {
        startRound();
        dealt = enemy.takeDamage(player.attackDamage());
        crit = player.crit;
        endRound();
    }

    // Uses skill 0 or 1 of the hero. Does nothing if there is not enough mana.
    public void useSkill(int skillNumber) {
        Skill skill = player.hero.skills[skillNumber];
        if (!player.spendMana(skill.mana))
            return;
        startRound();
        dealt = enemy.takeDamage(skill.damage(player));
        crit = player.crit;
        used = skill.name;
        endRound();
    }

    // Doubles defense for the next hit and gives the hero's Defend bonus.
    public void defend() {
        startRound();
        player.guarding = true;
        player.heal(player.hero.defendHp);
        player.restoreMana(player.hero.defendMana);
        endRound();
    }

    // Drinks the potion at this inventory position. Does nothing if it would not help.
    public void drinkPotion(int inventoryIndex) {
        if (!player.canUsePotion(inventoryIndex))
            return;
        startRound();
        player.usePotion(inventoryIndex);
        endRound();
    }

    // Clears the last round and remembers HP and mana so we can show what changed.
    private void startRound() {
        dealt = taken = healed = manaGained = 0;
        crit = blocked = false;
        used = "";
        enemy.move = "";
        hpBefore = player.hp;
        manaBefore = player.mana;
    }

    // Records what the player gained, then lets the enemy answer if it is still alive.
    private void endRound() {
        healed = player.hp - hpBefore;
        manaGained = Math.max(0, player.mana - manaBefore);
        if (enemy.isDead())
            return;
        blocked = player.guarding;
        taken = enemy.act(player);
        blocked = blocked && taken > 0;
    }
}
