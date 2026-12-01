package looting;

import materials.Armor;
import materials.Gear;
import materials.Potion;
import materials.Weapon;
import player.Hero;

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

    // Gear tier found in chests: tier 1 near the start, at most tier 3.
    private static int chestTier(int distance) {
        int tier = 1;
        if (distance > 1) {
            tier = 1 + (distance - 1) / 3;
        }
        return Math.min(tier, 3);
    }

    // Gear tier sold in the shop: grows with distance, but any shop can also roll
    // Void gear (10%) or Obsidian or better (20%). At most tier 4.
    private static int shopTier(int distance, Random rnd) {
        int tier = (distance + 1) / 2;
        int roll = rnd.nextInt(100);
        if (roll < 10)
            tier = 4;
        else if (roll < 30)
            tier = Math.max(tier, 3);
        return Math.min(tier, 4);
    }

    public static Weapon shopWeapon(Hero hero, int distance, Random rnd) {
        return Gear.weapon(hero.name, shopTier(distance, rnd));
    }

    public static Armor shopArmor(Hero hero, int distance, Random rnd) {
        return Gear.armor(hero.name, shopTier(distance, rnd));
    }
}
