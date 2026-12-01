package ui;

import fighting.Enemy;
import player.Player;
import world.Game;

import static ui.Term.*;

// The fight screen. Shows both fighters and asks the player for an action each turn.
public class FightingScreen {
    // Runs one whole fight: asks for an action each turn until the player or the enemy dies.
    public static void run(Game game) {
        drain();
        Enemy enemy = game.fighting;
        Player p = game.player;
        String last = "";
        while (game.fighting != null) {
            draw(game, enemy, last, true);
            char c = key();
            if (c == 'i' || c == '5') {
                if (p.potionCount() == 0) {
                    last = paint(RED, "No potions in your inventory.");
                    continue;
                }
                int potionIndex = PotionScreen.choose(game);
                if (potionIndex < 0) continue;
                if (!p.canUsePotion(potionIndex)) {
                    last = paint(RED, "That potion cannot restore HP or MP right now.");
                    continue;
                }
                game.combatPotion(potionIndex);
                last = "";
                continue;
            }

            int action = "1234".indexOf(c);
            if (action < 0) continue;
            String problem = problem(p, action);
            if (problem != null) {
                last = paint(RED, problem);
                continue;
            }
            if (action == 0) game.combatAttack();
            else if (action <= 2) game.combatSkill(action - 1);
            else game.combatDefend();
            last = "";
        }
        draw(game, enemy, last, false);
        pause("press any key to continue");
    }

    // Explains why an action cannot be used right now, or returns null if it can.
    private static String problem(Player p, int action) {
        if ((action == 1 || action == 2) && p.mana < p.hero.skills[action - 1].mana) return "Not enough mana.";
        return null;
    }

    // Draws the fight screen: both health bars, the last round summary and the action list.
    private static void draw(Game g, Enemy e, String last, boolean active) {
        clearAll();
        Player p = g.player;
        String tag = e.guarding ? "  GUARDING" : e.enraged ? "  ENRAGED" : "";
        println();
        println(active && e.heavyNext ? paint(RED, "!!  HEAVY ATTACK INCOMING  !!") : "");
        println();
        println(paint(RED, e.name) + dim(tag));
        println(paint(GREEN, "HP ") + bar(e.hp, e.maxHp, 30, GREEN) + String.format(" %d / %d", e.hp, e.maxHp));
        String foe = g.dealt > 0 ? paint(g.crit ? ORANGE : WHITE, "- " + g.dealt + (g.used.isEmpty() ? "" : " (" + g.used + ")") + (g.crit ? " CRIT!" : "")) : "";
        println(e.move.equals("heal") ? foe + dim("   heals") : foe);
        println();
        println(paint(heroColor(p.hero), p.name) + "  Lv " + p.level + dim(p.guarding ? "  GUARDING" : ""));
        println(paint(GREEN, "HP ") + bar(p.hp, p.maxHp, 30, GREEN) + String.format(" %d / %d", p.hp, p.maxHp));
        println(paint(BLUE, "MP ") + bar(p.mana, p.maxMana, 23, BLUE) + String.format(" %d / %d", p.mana, p.maxMana));
        String you = "";
        if (g.taken > 0) you += paint(RED, "- " + g.taken + (g.blocked ? " (Guarded)" : "") + (e.move.equals("breath") ? " (Flame Breath)" : e.crit ? " CRIT!" : "")) + "   ";
        if (g.healed > 0) you += paint(GREEN, "+ " + g.healed + " HP") + "   ";
        if (g.manaGained > 0) you += paint(BLUE, "+ " + g.manaGained + " MP");
        println(you);
        println();
        println(last);
        println();
        if (!active) {
            println(p.isDead() ? paint(RED, "You died.") : paint(GREEN, "Victory!") + "   +" + g.reward + " gold   +" + g.xpGain + " XP");
            println();
            return;
        }
        var first = p.hero.skills[0];
        var second = p.hero.skills[1];
        String skill1 = "2  " + String.format("%-14s %d MP", first.name, first.mana);
        String skill2 = "3  " + String.format("%-14s %d MP", second.name, second.mana);
        println("1  Attack");
        println(dimUnless(p.mana >= first.mana, skill1));
        println(dimUnless(p.mana >= second.mana, skill2));
        println("4  Defend         DEF x2, " + p.hero.defendBonus());
        println("i  Choose potion x" + p.potionCount());
        println();
    }
}
