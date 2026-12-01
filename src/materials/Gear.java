package materials;

import java.util.Map;

// Every fixed weapon and armor in the game, in one place. Edit the numbers here.
// Each hero has 5 entries: index 0 is the starting gear, 1 to 4 are tiers 1 to 4
// (tier 4 is the Void gear, only sold in the shop).
public class Gear {
    private record W(String name, int attack, int crit, int price) {}   // crit is the extra % chance
    private record A(String name, int defense, int maxHp, int price) {}

    private static final Map<String, W[]> WEAPONS = Map.of(
            "Warrior", new W[]{
                    new W("Rusty Claymore", 8, 4, 25),
                    new W("Stone Claymore", 6, 5, 40),
                    new W("Iron Claymore", 14, 8, 110),
                    new W("Obsidian Claymore", 24, 12, 220),
                    new W("Void Greatsword", 38, 20, 320)},
            "Mage", new W[]{
                    new W("Apprentice Wand", 12, 6, 25),
                    new W("Oak Wand", 6, 5, 40),
                    new W("Rune Wand", 14, 8, 110),
                    new W("Obsidian Wand", 24, 12, 220),
                    new W("Void Scepter", 38, 20, 320)},
            "Rogue", new W[]{
                    new W("Dual Daggers", 9, 14, 25),
                    new W("Stone Daggers", 6, 5, 40),
                    new W("Iron Daggers", 14, 8, 110),
                    new W("Obsidian Daggers", 24, 12, 220),
                    new W("Void Blade", 38, 20, 320)});

    private static final Map<String, A[]> ARMORS = Map.of(
            "Warrior", new A[]{
                    new A("Leather Armor", 5, 25, 30),
                    new A("Stone Armor", 4, 20, 40),
                    new A("Iron Armor", 9, 45, 110),
                    new A("Obsidian Armor", 16, 80, 220),
                    new A("Void Protection", 26, 140, 320)},
            "Mage", new A[]{
                    new A("Silk Robes", 3, 20, 30),
                    new A("Wool Robes", 4, 20, 40),
                    new A("Rune Robes", 9, 45, 110),
                    new A("Obsidian Robes", 16, 80, 220),
                    new A("Void Protection", 26, 140, 320)},
            "Rogue", new A[]{
                    new A("Leather Cloak", 3, 15, 30),
                    new A("Stone Cloak", 4, 20, 40),
                    new A("Iron Cloak", 9, 45, 110),
                    new A("Obsidian Cloak", 16, 80, 220),
                    new A("Void Protection", 26, 140, 320)});

    // A new weapon for the hero ("Warrior", "Mage" or "Rogue"). Tier 0 is the starting weapon.
    public static Weapon weapon(String hero, int tier) {
        W w = WEAPONS.get(hero)[tier];
        return new Weapon(w.name(), w.attack(), w.crit(), w.price());
    }

    // A new armor for the hero. Tier 0 is the starting armor.
    public static Armor armor(String hero, int tier) {
        A a = ARMORS.get(hero)[tier];
        return new Armor(a.name(), a.defense(), a.maxHp(), a.price());
    }
}
