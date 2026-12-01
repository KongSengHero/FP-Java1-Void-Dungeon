package looting;

import materials.Gear;
import materials.Item;
import materials.Potion;
import player.Hero;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Loot {

    // Picks a random potion: Mixed 40%, Healing 27%, Mana 25%, Great 8%.
    public static Potion randomPotion(Random rnd) {
        int roll = rnd.nextInt(100);
        if (roll < 40)
            return Potion.mixed();
        if (roll < 67)
            return Potion.healing();
        if (roll < 92)
            return Potion.mana();
        return Potion.great();
    }

    // Rolls the content of a chest. Farther areas give more gold and better gear.
    public static Treasure rollChest(Hero hero, int distance, Random rnd) {
        Treasure t = new Treasure();
        t.gold = 3 + distance + rnd.nextInt(4);
        int roll = rnd.nextInt(100);
        if (roll < 28) 
            t.item = randomPotion(rnd);
        else if (roll < 36) 
            t.item = Gear.weapon(hero.name, chestTier(distance));
        else if (roll < 44) 
            t.item = Gear.armor(hero.name, chestTier(distance));
        return t;
    }

    // Gear tier found in chests: Iron (1) up to 3 steps from the start, then Obsidian (2).
    private static int chestTier(int distance) {
        return distance <= 3 ? 1 : 2;
    }

    // Gear tier sold in the shop: Void (3) 10% of the time or 7+ steps away,
    // Obsidian (2) 20% of the time or 5+ steps away, otherwise Iron (1).
    private static int shopTier(int distance, Random rnd) {
        int roll = rnd.nextInt(100);
        if (roll < 50 || distance >= 7)
            return 3;
        if (roll < 60 || distance >= 5)
            return 2;
        return 1;
    }

    // What the shop sells: all six potions, one weapon and one armor.
    public static List<Item> shopStock(Hero hero, int distance, Random rnd) {
        List<Item> stock = new ArrayList<Item>();
        stock.add(Potion.healing());
        stock.add(Potion.mana());
        stock.add(Potion.mixed());
        stock.add(Potion.great());
        stock.add(Potion.damage());
        stock.add(Potion.defense());
        stock.add(Gear.weapon(hero.name, shopTier(distance, rnd)));
        stock.add(Gear.armor(hero.name, shopTier(distance, rnd)));
        stock.add(Gear.weapon(hero.name, shopTier(distance, rnd)));
        stock.add(Gear.armor(hero.name, shopTier(distance, rnd)));
        return stock;
    }
}
