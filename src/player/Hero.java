package player;

import materials.Armor;
import materials.Gear;
import materials.Weapon;

public class Hero {
    public static final Hero WARRIOR = new Hero("Warrior", "Heavy armor, huge health and crushing strikes.", 150, 40, 18, 12, 0, 12, 0, Skill.SHIELD_SLAM, Skill.WHIRLWIND);
    public static final Hero MAGE = new Hero("Mage", "Arcane specialist: stronger spells, high mana and improved durability.", 100, 120, 24, 6, 0, 0, 15, Skill.FIREBALL, Skill.FROST_NOVA);
    public static final Hero ROGUE = new Hero("Rogue", "Fast and deadly: +10% critical hit chance.", 110, 65, 20, 8, 10, 5, 5, Skill.SHADOW_STRIKE, Skill.POISON_DART);

    // The heroes in the order they appear in the selection menu.
    public static final Hero[] ALL = {WARRIOR, MAGE, ROGUE};

    public final String name;
    public final String description;
    public final int hp, mana, attack, defense;
    public final int crit;                  // extra critical hit chance in percent
    public final int defendHp, defendMana;  // HP and mana restored when using Defend
    public final Skill[] skills;
    public final Weapon weapon;             // starting gear
    public final Armor armor;

    private Hero(String name, String description, int hp, int mana, int attack, int defense, int crit, int defendHp, int defendMana, Skill first, Skill second) {
        this.name = name;
        this.description = description;
        this.hp = hp;
        this.mana = mana;
        this.attack = attack;
        this.defense = defense;
        this.crit = crit;
        this.defendHp = defendHp;
        this.defendMana = defendMana;
        this.skills = new Skill[]{first, second};
        this.weapon = Gear.weapon(name, 0);
        this.armor = Gear.armor(name, 0);
    }

    // Text for how much HP and mana Defend restores, for example "+12 HP" or "+5 HP, +5 MP".
    public String defendBonus() {
        if (defendHp > 0 && defendMana > 0) return "+" + defendHp + " HP, +" + defendMana + " MP";
        if (defendHp > 0) return "+" + defendHp + " HP";
        return "+" + defendMana + " MP";
    }
}
