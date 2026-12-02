package ui;

import fighting.Boss;
import fighting.Enemy;
import fighting.Fight;
import materials.Potion;
import player.Player;
import player.Skill;

import static ui.Term.*;

// The fight screen. Shows both fighters and asks the player for an action each turn.
public class FightingScreen {
    // Runs one whole fight: asks for an action each turn until the player or the enemy dies.
    public static void run(Fight fight) {
        drain();
        Player p = fight.player;
        String last = "";
        while (!fight.isOver()) {
            draw(fight, last, true);
            char c = key();
            last = "";
            if (c == 'e' || c == '5') {
                if (p.potionCount() == 0) {
                    last = paint(RED, "No ⚱ in your inventory.");
                    continue;
                }
                int potionIndex = PotionScreen.choose(p);
                if (potionIndex < 0) continue;
                if (!p.canUsePotion(potionIndex)) last = paint(RED, "That ⚱ cannot restore HP or MP right now.");
                else {
                    Potion potion = (Potion) p.inventory.get(potionIndex);
                    fight.drinkPotion(potionIndex);
                    if (potion.isBoost()) last = paint(ORANGE, potion.name + ": " + potion.stats());
                }
            }
            else if (c == '1') fight.attack();
            else if (c == '2' || c == '3') {
                int n = c - '2';
                if (p.mana < p.hero.skills[n].mana) last = paint(RED, "Not enough mana.");
                else fight.useSkill(n);
            }
            else if (c == '4') fight.defend();
        }
        draw(fight, last, false);
        pause("press any key to continue");
    }

    // Draws the fight screen: both health bars, the last round summary and the action list.
    private static void draw(Fight f, String last, boolean active) {
        clearAll();
        Player p = f.player;
        Enemy e = f.enemy;
        Boss boss = e instanceof Boss b ? b : null;
        String tag = e.guarding ? "  GUARDING" : boss != null && boss.enraged ? "  ENRAGED" : "";
        println();
        println(active && boss != null && boss.heavyNext ? paint(RED, "!!  HEAVY ATTACK INCOMING  !!") : "");
        println();
        println(paint(RED, e.name) + dim(tag));
        println(paint(GREEN, "HP ") + bar(e.hp, e.maxHp, 30, GREEN) + String.format(" %d / %d", e.hp, e.maxHp));
        String foe = f.dealt > 0 ? paint(f.crit ? ORANGE : WHITE, "- " + f.dealt + (f.used.isEmpty() ? "" : " (" + f.used + ")") + (f.crit ? " CRIT!" : "")) : "";
        println(e.move.equals("heal") ? foe + dim("   heals") : foe);
        println();
        println(paint(heroColor(p.hero), p.name) + "  Lv " + p.level + dim(p.guarding ? "  GUARDING" : ""));
        println(paint(GREEN, "HP ") + bar(p.hp, p.maxHp, 30, GREEN) + String.format(" %d / %d", p.hp, p.maxHp));
        println(paint(BLUE, "MP ") + bar(p.mana, p.maxMana, 23, BLUE) + String.format(" %d / %d", p.mana, p.maxMana));
        String you = "";
        if (f.taken > 0) you += paint(RED, "- " + f.taken + (f.blocked ? " (Guarded)" : "") + (e.move.equals("breath") ? " (Flame Breath)" : e.crit ? " CRIT!" : "")) + "   ";
        if (f.healed > 0) you += paint(GREEN, "+ " + f.healed + " HP") + "   ";
        if (f.manaGained > 0) you += paint(BLUE, "+ " + f.manaGained + " MP");
        println(you);
        println();
        println(last);
        println();
        if (!active) {
            println(p.isDead() ? paint(RED, "You died.") : paint(GREEN, "Victory!") + "   +" + e.goldReward + " ⛁   +" + e.xp + " XP");
            println();
            return;
        }
        println("1  Attack");
        for (int i = 0; i < 2; i++) {
            Skill s = p.hero.skills[i];
            println(dimUnless(p.mana >= s.mana, String.format("%d  %-14s %d MP", i + 2, s.name, s.mana)));
        }
        println("4  Defend         DEF x2, " + p.hero.defendBonus());
        println("e  Choose         ⚱ x" + p.potionCount());
        println();
    }
}
