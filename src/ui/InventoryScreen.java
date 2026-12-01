package ui;

import materials.Armor;
import materials.Item;
import materials.Potion;
import materials.Weapon;
import player.Player;
import world.Game;

import static ui.Term.*;

// The inventory screen: browse items, equip gear and drink potions.
public class InventoryScreen {
    public static void run(Game game) {
        Player p = game.player;
        int page = 0;
        String message = "";

        while (true) {
            int pages = Math.max(1, (p.inventory.size() + PAGE_SIZE - 1) / PAGE_SIZE);
            page = Math.min(page, pages - 1);
            int start = page * PAGE_SIZE;
            int end = Math.min(start + PAGE_SIZE, p.inventory.size());

            clearAll();
            println();
            println(paint(YELLOW, "INVENTORY") + "     " + paint(RED, "ATK " + p.getAttack())
                    + "   " + paint(BLUE, "DEF " + p.getDefense()) + "   " + paint(ORANGE, "Crit " + (int) p.critChance() + "%"));
            println("Equipped weapon: " + p.weapon.name + dim("  " + p.weapon.stats()));
            println("Equipped armor:  " + p.armor.name + dim("  " + p.armor.stats()));
            println();
            if (p.inventory.isEmpty()) {
                println("Your inventory is empty.");
            } else {
                for (int i = start; i < end; i++) {
                    Item it = p.inventory.get(i);
                    String state = (it == p.weapon || it == p.armor) ? paint(GREEN, " [EQUIPPED]") : "";
                    if (it.isUpgradeFor(p)) state += paint(CYAN, " [UPGRADE]");
                    String color = it instanceof Weapon ? RED : it instanceof Armor ? BLUE : GREEN;
                    String line = String.format("%d  " + paint(color, "%-24s") + " %-25s", i - start + 1, it.name, it.stats());
                    println(line + state);
                }
            }
            println();
            println(message);
            println(dim("1-8: select/use item"));
            println(dim("n: next page"));
            println(dim("b: last page"));
            println(dim("q: close"));

            char key = key();
            if (isClose(key)) return;
            message = "";
            page = turnPage(key, page, pages);

            int slot = key - '1';
            if (slot < 0 || slot >= end - start) continue;
            int inventoryIndex = start + slot;
            Item selected = p.inventory.get(inventoryIndex);
            if (selected instanceof Potion) {
                int hpBefore = p.hp;
                int manaBefore = p.mana;
                if (p.usePotion(inventoryIndex)) {
                    int hpRestored = p.hp - hpBefore;
                    int manaRestored = p.mana - manaBefore;
                    String restored = ((Potion) selected).isBoost() ? ((Potion) selected).stats() : ((hpRestored > 0 ? "+" + hpRestored + " HP" : "")
                            + (hpRestored > 0 && manaRestored > 0 ? ", " : "")
                            + (manaRestored > 0 ? "+" + manaRestored + " MP" : ""));
                    message = paint(GREEN, "Used " + selected.name + ": " + restored + ".");
                } else {
                    message = paint(RED, "That potion cannot restore HP or MP right now.");
                }
            } else if (p.equipItem(inventoryIndex)) {
                message = paint(GREEN, "Equipped " + selected.name + ".");
            }
        }
    }
}
