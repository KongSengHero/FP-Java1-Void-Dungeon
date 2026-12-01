package ui;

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
        println("Inventory: i");
        println();
        println(paint(YELLOW, "TIP:") + " Defending doubles your DEF against the next hit and gives your class bonus: ");
        println(paint(RED, "  Warrior:" + "+12 HP"));
        println(paint(CYAN, "  Mage:" + "+15 MP"));
        println(paint(YELLOW, "  Rogue:" + "+5 HP, +5 MP"));
        println();
        println(paint(RED, "E") + " Enemy");
        println(paint(RED, "BB") + " Void Dragon");
        println(paint(YELLOW, "C") + " Chest");
        println(paint(YELLOW, "HH") + " Sacred Exchange");
        println(paint(CYAN, "LR") + " Lost Realm");
        println();
        println("Your skills:");
        for (Skill s : game.player.hero.skills) println("    " + s.name + " (" + s.mana + " MP): " + dim(s.info()));
        println();
        pause("press any key to go back");
    }
}
