package player;

import materials.Armor;
import materials.Weapon;

public class Hero {
    public static final Hero WARRIOR = makeWarrior();
    public static final Hero MAGE = makeMage();
    public static final Hero ROGUE = makeRogue();

    // Store all three heroes in the order they appear in the selection menu.
    public static final Hero[] ALL = {WARRIOR, MAGE, ROGUE};

    public String name;
    public String description;
    public int hp, mana, attack, defense;
    public int crit;                    // Extra critical hit chance in percent.
    public int defendHp, defendMana;    // HP and mana restored when using Defend.
    public Skill[] skills;
    public Weapon weapon;
    public Armor armor;

    private Hero(String name, String description) {
        // Set the hero's name and description.
        this.name = name;
        this.description = description;
    }

    // Create the Warrior with its starting stats, skills and equipment.
    private static Hero makeWarrior() {
        Hero h = new Hero("Warrior", "Heavy armor, huge health and crushing strikes.");
        h.hp = 150;
        h.mana = 40;
        h.attack = 18;
        h.defense = 12;
        h.crit = 0;
        h.defendHp = 12;
        h.defendMana = 0;

        // Give the Warrior Shield Slam and Whirlwind.
        h.skills = new Skill[]{Skill.SHIELD_SLAM, Skill.WHIRLWIND};

        // Set the Warrior's starting weapon and armor.
        h.weapon = new Weapon("Rusty Claymore", 8, 4, 25);
        h.armor = new Armor("Splint Vest", 5, 25, 30);

        return h;
    }

    // Create the Mage with high mana and powerful magical skills.
    private static Hero makeMage() {
        // Create the Mage and set its description.
        Hero h = new Hero("Mage", "Arcane specialist: stronger spells, high mana and improved durability.");

        // Set the Mage's starting stats.
        h.hp = 100;
        h.mana = 120;
        h.attack = 24;
        h.defense = 6;
        h.crit = 0;

        // Defend restores 15 mana but does not restore HP.
        h.defendHp = 0;
        h.defendMana = 15;

        // Give the Mage Fireball and Frost Nova.
        h.skills = new Skill[]{Skill.FIREBALL, Skill.FROST_NOVA};

        // Equip the Mage with an Apprentice Wand.
        h.weapon = new Weapon("Apprentice Wand", 12, 6, 25);

        // Equip the Mage with Silk Robes.
        h.armor = new Armor("Silk Robes", 3, 20, 30);

        return h;
    }

    // Create the Rogue with balanced stats and higher critical hit chance.
    private static Hero makeRogue() {
        // Create the Rogue and set its description.
        Hero h = new Hero("Rogue", "Fast and deadly: +10% critical hit chance.");

        // Set the Rogue's starting stats.
        h.hp = 110;
        h.mana = 65;
        h.attack = 20;
        h.defense = 8;
        h.crit = 10;

        // Defend restores 5 HP and 5 mana.
        h.defendHp = 5;
        h.defendMana = 5;

        // Give the Rogue Shadow Strike and Poison Dart.
        h.skills = new Skill[]{Skill.SHADOW_STRIKE, Skill.POISON_DART};

        // Equip the Rogue with Dual Dirk.
        h.weapon = new Weapon("Dual Dirk", 9, 14, 25);

        // Equip the Rogue with Shadow Cowl.
        h.armor = new Armor("Shadow Cowl", 3, 15, 30);

        return h;
    }

    // Return a text description of how much HP and mana Defend restores.
    public String defendBonus() {

        // If the hero restores both HP and mana, display both bonuses.
        if (defendHp > 0 && defendMana > 0) {
            return "+" + defendHp + " HP, +" + defendMana + " MP";
        }

        // If the hero only restores HP, display the HP bonus.
        if (defendHp > 0) {
            return "+" + defendHp + " HP";
        }

        // Otherwise, display the mana bonus.
        return "+" + defendMana + " MP";
    }
}
