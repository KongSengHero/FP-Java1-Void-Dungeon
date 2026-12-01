package materials;

import player.Player;

public abstract class Item {
    public String name;
    public int price;

    public Item(String name, int price) {
        this.name = name;
        this.price = price;
    }

    // Short text with the numbers of this item, shown in lists.
    public abstract String stats();

    // True if this item is better than what the player wears now. Only gear can be
    // an upgrade.
    public boolean isUpgradeFor(Player player) {
        return false;
    }
}
