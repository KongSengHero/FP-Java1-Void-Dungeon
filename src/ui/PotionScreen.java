package ui;

import materials.Item;
import materials.Potion;
import player.Player;
import world.Game;

import java.util.ArrayList;
import java.util.List;
import static ui.Term.*;

// The potion picker used during a fight.
public class PotionScreen {
    // Lets the player pick a potion (used in fights). Returns its inventory index, or -1 if cancelled.
    public static int choose(Game game) {
        Player p = game.player;
        List<Integer> potionIndexes = new ArrayList<Integer>();
        for (int i = 0; i < p.inventory.size(); i++) {
            if (p.inventory.get(i) instanceof Potion) potionIndexes.add(i);
        }
        if (potionIndexes.isEmpty()) return -1;

        int page = 0;
        while (true) {
            int pages = (potionIndexes.size() + PAGE_SIZE - 1) / PAGE_SIZE;
            int start = page * PAGE_SIZE;
            int end = Math.min(start + PAGE_SIZE, potionIndexes.size());

            clearAll();
            println();
            println(paint(GREEN, "CHOOSE A ⚱ FROM INVENTORY") + "     HP " + p.hp + "/" + p.maxHp
                    + "   MP " + p.mana + "/" + p.maxMana);
            println();
            for (int i = start; i < end; i++) {
                Item potion = p.inventory.get(potionIndexes.get(i));
                String line = String.format("%d  %-24s %s", i - start + 1, potion.name, potion.stats());
                boolean usable = p.canUsePotion(potionIndexes.get(i));
                println(usable ? line : dim(line + "  (no effect right now)"));
            }
            println();
            println(dim("1-8: use ⚱"));
            printPageKeys();

            char key = key();
            if (isClose(key)) return -1;
            page = turnPage(key, page, pages);
            int slot = key - '1';
            if (slot >= 0 && slot < end - start) return potionIndexes.get(start + slot);
        }
    }
}
