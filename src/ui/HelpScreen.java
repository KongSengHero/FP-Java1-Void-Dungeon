package ui;

import player.Hero;
import player.Skill;
import world.Game;

import static ui.Term.*;

// The how-to-play screen.
public class HelpScreen {
    // Shows the how-to-play screen.
    public static void show(Game game) {
        clearAll();
        println();
        println(paint(YELLOW, "How to play"));
        println();
        println("Movement: w a s d / ← ↑ → ↓");
        println("Interaction: Walk into them.");
        println("Inventory: e");
        println();
        println(paint(YELLOW, "TIP:") + " Defending doubles your DEF against the next hit and gives your class bonus: ");
        for (Hero h : Hero.ALL) println(paint(heroColor(h), "  " + h.name + ": " + h.defendBonus()));
        println();
        println(paint(RED, "E") + "  Enemy");
        println(paint(YELLOW, "C") + "  Chest");
        println(paint(RED, "DD") + " Void Dragon       (D on the small map)");
        println(paint(YELLOW, "SS") + " Sacred Exchange   (S on the small map)");
        println(paint(CYAN, "RR") + " Lost Realm        (R on the small map)");
        println();
        println("Your skills:");
        for (Skill s : game.player.hero.skills) println("    " + s.info());
        println();
        pause("press any key to go back");
    }
}
