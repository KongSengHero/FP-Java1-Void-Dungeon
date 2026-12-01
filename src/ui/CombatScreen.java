package ui;

import fighting.Enemy;
import player.Player;
import world.Game;

import static ui.Term.*;

// The fight screen. Shows both fighters and asks the player for an action each turn.
public class CombatScreen {
    private static final String SEP = "   ";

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
                int potionIndex = InventoryScreen.choosePotion(game);
                if (potionIndex < 0) continue;
                if (!p.canUsePotion(potionIndex)) {
                    last = paint(RED, "That potion cannot restore HP or MP right now.");
                    continue;
                }
                game.combatPotion(potionIndex);
                last = news(game, enemy);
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
            last = news(game, enemy);
        }
        draw(game, enemy, last, false);
        pause("press any key to continue");
    }

    // Explains why an action cannot be used right now, or returns null if it can.
    private static String problem(Player p, int action) {
        if ((action == 1 || action == 2) && p.mana < p.hero.skills[action - 1].mana) return "Not enough mana.";
        return null;
    }

    // Builds the one-line summary of what happened in the last round.
    private static String news(Game g, Enemy e) {
        String s = "";
        if (g.dealt > 0) {
            String what = (g.crit ? "CRIT! " : "") + (g.used.equals("") ? "You hit " : g.used + " ") + g.dealt;
            s += paint(g.crit ? ORANGE : WHITE, what) + SEP;
        }
        if (g.healed > 0) s += paint(GREEN, "+" + g.healed + " HP") + SEP;
        if (g.manaGained > 0) s += paint(BLUE, "+" + g.manaGained + " MP") + SEP;
        if (g.taken > 0) {
            String what = e.move.equals("breath") ? "Flame Breath " : e.name + (e.crit ? " CRIT " : " hits ");
            s += paint(RED, (g.blocked ? "Guarded! " : "") + what + g.taken) + SEP;
        } else if (e.move.equals("guard") || e.move.equals("heal")) {
            s += dim(e.name + (e.move.equals("guard") ? " guards" : " heals")) + SEP;
        }
        if (g.reward > 0) s += paint(YELLOW, "+" + g.reward + " gold") + SEP + paint(MAGENTA, "+" + g.xpGain + " XP");
        return s;
    }

    // Draws the fight screen: both health bars, the last round summary and the action list.
    private static void draw(Game g, Enemy e, String last, boolean active) {
        clear();
        Player p = g.player;
        String tag = e.guarding ? "  GUARDING" : e.enraged ? "  ENRAGED" : "";
        println();
        println("  " + paint(RED, e.name) + dim(tag));
        println("  HP " + bar(e.hp, e.maxHp, 24, hpColor(e.hp, e.maxHp)) + String.format(" %d / %d", e.hp, e.maxHp));
        println(active && e.heavyNext ? paint(RED, "  !!  HEAVY ATTACK INCOMING  !!") : "");
        println();
        println("  " + paint(heroColor(p.hero), p.name) + "  Lv " + p.level + dim(p.guarding ? "  GUARDING" : ""));
        println("  HP " + bar(p.hp, p.maxHp, 24, hpColor(p.hp, p.maxHp)) + String.format(" %d / %d", p.hp, p.maxHp));
        println("  MP " + bar(p.mana, p.maxMana, 24, BLUE) + String.format(" %d / %d", p.mana, p.maxMana));
        println();
        println("  " + last);
        println();
        if (!active) {
            println("  " + (p.isDead() ? paint(RED, "You died.") : paint(GREEN, "Victory!")));
            println();
            return;
        }
        String[] name = {"Attack", p.hero.skills[0].name, p.hero.skills[1].name, "Defend", "Choose potion"};
        String[] cost = {"", p.hero.skills[0].mana + " MP", p.hero.skills[1].mana + " MP", "DEF x2, " + p.hero.defendBonus(), "x" + p.potionCount()};
        for (int i = 0; i < 4; i++) {
            String line = String.format("   %d  %-14s %s", i + 1, name[i], cost[i]);
            println(problem(p, i) == null ? line : dim(line));
        }
        println(String.format("   i/5  %-12s %s", name[4], cost[4]));
        println();
    }
}
