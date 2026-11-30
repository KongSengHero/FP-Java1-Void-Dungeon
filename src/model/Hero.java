
package model;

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

    // // ===== SELF-TEST (run this file's main method; you do not need to change anything below) =====

    // private static void need(boolean ok, String message) {
    //     if (!ok) throw new AssertionError(message);
    // }

    // public static void main(String[] args) {
    //     System.out.println("=== Testing Hero.java (Member 3) ===");

    //     need(Hero.ALL.length == 3 && Hero.ALL[0] == Hero.WARRIOR && Hero.ALL[1] == Hero.MAGE && Hero.ALL[2] == Hero.ROGUE,
    //             "ALL should be Warrior, Mage, Rogue (all must exist)");
    //     System.out.println("[PASS] Three heroes in the ALL list, in menu order");

    //     Hero w = Hero.WARRIOR;
    //     need(w.name.equals("Warrior") && w.hp == 150 && w.mana == 40 && w.attack == 18 && w.defense == 12 && w.crit == 0
    //             && w.defendHp == 12 && w.defendMana == 0, "Warrior stats wrong");
    //     System.out.println("[PASS] Warrior stats are correct");

    //     Hero m = Hero.MAGE;
    //     need(m.name.equals("Mage") && m.hp == 100 && m.mana == 120 && m.attack == 24 && m.defense == 6 && m.crit == 0
    //             && m.defendHp == 0 && m.defendMana == 15, "Mage stats wrong");
    //     need(m.skills.length == 2 && m.skills[0] == Skill.FIREBALL && m.skills[1] == Skill.FROST_NOVA, "Mage skills should be Fireball and Frost Nova");
    //     need(m.weapon.name.equals("Apprentice Wand") && m.weapon.attack == 12 && m.weapon.crit == 6 && m.weapon.price == 25, "Mage weapon wrong");
    //     need(m.armor.name.equals("Silk Robes") && m.armor.defense == 3 && m.armor.maxHp == 20 && m.armor.price == 30, "Mage armor wrong");
    //     need(m.description.equals("Arcane specialist: stronger spells, high mana and improved durability."), "Mage description wrong");
    //     System.out.println("[PASS] Mage stats, skills and gear are correct");

    //     Hero r = Hero.ROGUE;
    //     need(r.name.equals("Rogue") && r.hp == 110 && r.mana == 65 && r.attack == 20 && r.defense == 8 && r.crit == 10
    //             && r.defendHp == 5 && r.defendMana == 5, "Rogue stats wrong");
    //     need(r.skills.length == 2 && r.skills[0] == Skill.SHADOW_STRIKE && r.skills[1] == Skill.POISON_DART, "Rogue skills should be Shadow Strike and Poison Dart");
    //     need(r.weapon.name.equals("Dual Dirk") && r.weapon.attack == 9 && r.weapon.crit == 14 && r.weapon.price == 25, "Rogue weapon wrong");
    //     need(r.armor.name.equals("Shadow Cowl") && r.armor.defense == 3 && r.armor.maxHp == 15 && r.armor.price == 30, "Rogue armor wrong");
    //     need(r.description.equals("Fast and deadly: +10% critical hit chance."), "Rogue description wrong");
    //     System.out.println("[PASS] Rogue stats, skills and gear are correct");

    //     need(w.defendBonus().equals("+12 HP"), "Warrior defendBonus should be \"+12 HP\", got \"" + w.defendBonus() + "\"");
    //     need(m.defendBonus().equals("+15 MP"), "Mage defendBonus should be \"+15 MP\", got \"" + m.defendBonus() + "\"");
    //     need(r.defendBonus().equals("+5 HP, +5 MP"), "Rogue defendBonus should be \"+5 HP, +5 MP\", got \"" + r.defendBonus() + "\"");
    //     System.out.println("[PASS] defendBonus text is correct for all three heroes");

    //     System.out.println("[SUCCESS] Hero self-test passed successfully!");
    // }
}
