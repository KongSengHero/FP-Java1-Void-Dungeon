package ui;

import materials.Item;
import materials.Potion;
import player.Player;
import world.Area;
import world.Game;

import static ui.Term.*;

// The Sacred Exchange: buy items with gold.
public class ShopScreen {
    public static void run(Game game) {
        drain();
        Player p = game.player;
        String message = "";
        while (true) {
            Area shop = game.currentArea();
            clearAll();
            println();
            println(paint(YELLOW, "SACRED EXCHANGE         "));
            println(paint(YELLOW, p.gold + " ⛁   ") + paint(GREEN, p.potionCount() + " ⚱"));
            println();
            for (int i = 0; i < shop.shopStock.size(); i++) {
                Item it = shop.shopStock.get(i);
                String note = "";
                if (!(it instanceof Potion)) {
                    note = it.isUpgradeFor(p) ? "upgrade" : "not an upgrade";
                }
                String line = String.format("%d  %-16s %-18s %4d ⛁   %s", i + 1, it.name, it.stats(), it.price, note);
                println(dimUnless(p.gold >= it.price, line));
            }
            println();
            println(message);
            println(dim("press a number to buy, Enter to leave; equip items later from i"));
            char c = key();
            if (isClose(c)) break;
            message = "";
            int i = c - '1';
            if (i >= 0 && i < shop.shopStock.size()) {
                Item it = shop.shopStock.get(i);
                message = game.buy(i) ? paint(GREEN, "Bought " + it.name + "!")
                        : paint(RED, "Not enough ⛁.");
            }
        }
        game.inShop = false;
    }
}
