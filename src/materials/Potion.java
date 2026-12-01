package materials;

public class Potion extends Item {
    public int healHp;
    public int mana;  // mana restored
    public int atkBoost;
    public int defBoost;

    public Potion(String name, int healHp, int mana, int atkBoost, int defBoost, int price) {
        super(name, price);
        this.healHp = healHp;
        this.mana = mana;
        this.atkBoost = atkBoost;
        this.defBoost = defBoost;
    }

    public static Potion damage()   { return new Potion("Damage Potion", 0, 0, 2, 0, 80); }
    public static Potion defense()  { return new Potion("Defense Potion", 0, 0, 0, 2, 80); }
    public static Potion healing()  { return new Potion("Healing Potion", 110, 0, 0, 0, 75); }
    public static Potion mana()     { return new Potion("Mana Potion", 0, 60, 0, 0, 70); }
    public static Potion mixed()    { return new Potion("Mixed Potion", 75, 30, 0, 0, 60); }
    public static Potion great()    { return new Potion("Great Potion", 140, 55, 0, 0, 135); }

    public String stats() {
       if (atkBoost > 0) return "+" + atkBoost + " ATK";
       if (defBoost > 0) return "+" + defBoost + " DEF";
       return healHp + " HP, " + mana + " MP";
    }
}
