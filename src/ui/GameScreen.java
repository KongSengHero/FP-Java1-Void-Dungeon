package ui;

import fighting.Enemy;
import looting.Treasure;
import materials.Armor;
import materials.Potion;
import materials.Weapon;
import player.Player;
import world.Area;
import world.Game;

import static ui.Term.*;

// The main screen while walking around the dungeon.
public class GameScreen {
    private final Game game;
    private String notice = "";

    public GameScreen(Game game) {
        this.game = game;
    }

    // The main loop: draw the room, read a key, walk, and open fights, the shop or the inventory.
    public boolean play() {
        while (!game.gameOver && !game.won) {
            draw();
            char key = key();
            int level = game.player.level;
            if (key == 'q') {
                if (confirmQuit()) return false;
                continue;
            }
            else if (key == 'i') {
                InventoryScreen.run(game);
                notice = "";
                continue;
            }
            else if (key == '?') {
                HelpScreen.show(game);
                continue;
            }
            else if ("wdsa".indexOf(key) >= 0) game.move("wdsa".indexOf(key));
            else continue;
            
            if (game.fight != null) {
                Enemy enemy = game.fight.enemy;
                FightingScreen.run(game.fight);
                game.endFight();
                notice = paint(YELLOW, "+" + enemy.goldReward + " ⛁") + "   " + paint(MAGENTA, "+" + enemy.xp + " XP")
                        + (game.player.level > level ? "   " + paint(GREEN, "Level up!") : "");
            }
            else if (game.inShop) {
                ShopScreen.run(game);
                notice = "";
            }
            else {
                notice = game.lastChest != null ? chestNotice(game.lastChest) : paint(CYAN, game.lastMessage);
                game.lastChest = null;
                game.lastMessage = "";
            }
        }
        return true;
    }

    // What a chest gave, for example "+7 ⛁      +1 ⚱". Colors match the inventory list.
    private static String chestNotice(Treasure t) {
        String s = paint(YELLOW, "+" + t.gold + " ⛁");
        if (t.item instanceof Potion) s += "      " + paint(GREEN, "+1 ⚱");
        if (t.item instanceof Weapon) s += "      " + paint(RED, "+1 Weapon");
        if (t.item instanceof Armor) s += "      " + paint(BLUE, "+1 Armor");
        return s;
    }

    // Draws the status bar, the current area, the small map and the latest notice.
    private void draw() {
        clearAll();
        Player p = game.player;
        println();
        println(paint(heroColor(p.hero), p.hero.name) + "   Lv " + p.level + dim("   XP " + p.xp + "/" + p.xpNext));
        println(paint(GREEN, "HP ") + bar(p.hp, p.maxHp, 20, GREEN) + String.format(" %3d/%d", p.hp, p.maxHp));
        println(paint(BLUE, "MP ") + bar(p.mana, p.maxMana, 15, BLUE) + String.format(" %3d/%d", p.mana, p.maxMana));
        println(paint(YELLOW, p.gold + " ⛁   ") + paint(GREEN, p.potionCount() + " ⚱"));
        println();
        String[] map = minimap();
        for (int r = 0; r < game.currentArea().grid.length; r++) println(row(r) + (r < map.length ? "     " + map[r] : ""));
        println();
        println(notice);
        println(dim("wasd or arrows: move   i: inventory   ?: help   q: quit"));
    }


    // Draws one row of the current area (walls, doors, enemies, chests, the player).
    private String row(int r) {
        Area a = game.currentArea();
        String s = "";
        for (int c = 0; c < a.grid[r].length; c++) {
            char spot = a.grid[r][c];
            if (r == game.playerRow && c == game.playerCol) s += paint("1;" + heroColor(game.player.hero), "@ ");
            else if (spot == 'E') s += paint(RED, "E ");
            else if (spot == 'C') s += paint(YELLOW, "C ");
            else if (spot == 'D') s += paint(RED, "DD");
            else if (spot == 'S') s += paint(YELLOW, "SS");
            else if (spot == 'R') s += paint(a.realmUsed ? GRAY : CYAN, "RR");
            else if (spot == '#') s += dim(ascii ? "##" : "▒▒");
            else if (spot == '+') s += paint(BROWN, ascii ? "::" : "░░");
            else if (spot == ' ') s += "  ";
            else s += dim(ascii ? ". " : "· ");
        }
        return s;
    }



    // Builds the small map of all areas shown on the right.
    private String[] minimap() {
        int n = Game.SIZE;
        String[] lines = new String[2 * n - 1];
        for (int r = 0; r < n; r++) {
            String cells = "", links = "";
            for (int c = 0; c < n; c++) {
                Area a = game.areas[r][c];
                cells += (a == null ? "   " : cell(r, c)) + (a != null && game.isArea(r, c + 1) ? dim(ascii ? "-" : "─") : " ");
                links += (a != null && game.isArea(r + 1, c) ? dim(ascii ? " | " : " │ ") : "   ") + " ";
            }
            lines[2 * r] = cells;
            if (r < n - 1) lines[2 * r + 1] = links;
        }
        return lines;
    }

    // Draws one area of the small map: @ = you, ? = not visited, otherwise its letter or enemy count.
    private String cell(int r, int c) {
        Area a = game.areas[r][c];
        String inner;
        if (r == game.areaRow && c == game.areaCol) inner = paint(WHITE, "@");
        else if (!game.visited[r][c]) inner = dim("?");
        else if (r == game.startRow && c == game.startCol) inner = paint(GREEN, "S");
        else if (a.has('D')) inner = paint(RED, "D");
        else if (a.has('S')) inner = paint(YELLOW, "S");
        else if (a.has('R')) inner = paint(CYAN, "R");
        else if (a.countObjects() == 0) inner = dim(ascii ? "." : "·");
        else inner = paint(WHITE, "" + a.countObjects());
        return dim("[") + inner + dim("]");
    }


    // Asks "Quit to the menu?" and returns true if the player pressed y.
    private boolean confirmQuit() {
        clearAll();
        println();
        println("Quit to the menu?  " + paint(YELLOW, "y") + " / " + paint(YELLOW, "n"));
        drain();
        return key() == 'y';
    }
}
