package ui;

import player.Player;
import world.Area;
import world.Game;
import world.WorldMap;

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
            int gold = game.player.gold, level = game.player.level;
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
            
            if (game.fighting != null) {
                FightingScreen.run(game);
                notice = paint(YELLOW, "+" + game.reward + " ⛁") + "   " + paint(MAGENTA, "+" + game.xpGain + " XP")
                        + (game.player.level > level ? "   " + paint(GREEN, "Level up!") : "");
            }
            else if (game.inShop) {
                ShopScreen.run(game);
                notice = "";
            }
            else {
                notice = (game.player.gold > gold ? paint(YELLOW, "+" + (game.player.gold - gold) + " ⛁") + "   " : "")
                        + paint(CYAN, game.lastMessage);
                game.lastMessage = "";
            }
        }
        return true;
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
        for (int r = 0; r < Area.ROWS; r++) println(row(r) + (r < map.length ? "     " + map[r] : ""));
        println();
        println(notice);
        println(dim("wasd or arrows: move   i: inventory   ?: help   q: quit"));
    }


    // Draws one row of the current area (walls, doors, enemies, chests, the player).
    private String row(int r) {
        Area a = game.currentArea();
        String s = "";
        for (int c = 0; c < Area.COLS; c++) {
            int obj = a.objects[r][c];
            if (r == game.playerRow && c == game.playerCol) s += paint("1;" + heroColor(game.player.hero), "@ ");
            else if (obj == Area.ENEMY) s += paint(RED, "E ");
            else if (obj == Area.CHEST) s += paint(YELLOW, "C ");
            else if (obj == Area.OBJ_BOSS) s += paint(RED, "DD");
            else if (obj == Area.OBJ_SHOP) s += paint(YELLOW, "SS");
            else if (obj == Area.OBJ_REALM) s += paint(a.realmUsed ? GRAY : CYAN, "RR");
            else if (a.tiles[r][c] == Area.WALL) s += dim(ascii ? "##" : "▒▒");
            else if (a.tiles[r][c] == Area.DOOR) s += paint(BROWN, door());
            else s += dim(ascii ? ". " : "· ");
        }
        return s;
    }

    // The door symbol.
    private static String door() { return ascii ? "::" : "░░"; }


    // Builds the small map of all areas shown on the right.
    private String[] minimap() {
        int n = WorldMap.SIZE;
        String[] lines = new String[2 * n - 1];
        for (int r = 0; r < n; r++) {
            String cells = "", links = "";
            for (int c = 0; c < n; c++) {
                Area a = game.areas[r][c];
                cells += (a == null ? "   " : cell(a)) + (a != null && game.world.isArea(r, c + 1) ? dim(ascii ? "-" : "─") : " ");
                links += (a != null && game.world.isArea(r + 1, c) ? dim(ascii ? " | " : " │ ") : "   ") + " ";
            }
            lines[2 * r] = cells;
            if (r < n - 1) lines[2 * r + 1] = links;
        }
        return lines;
    }

    // Draws one area of the small map: @ = you, ? = not visited, otherwise its letter or enemy count.
    private String cell(Area a) {
        String inner;
        if (a.row == game.areaRow && a.col == game.areaCol) inner = paint(WHITE, "@");
        else if (!game.visited[a.row][a.col]) inner = dim("?");
        else {
            char sym = Game.symbol(a);
            String[] color = {GREEN, WHITE, YELLOW, CYAN, RED};
            inner = sym == '0' ? dim(ascii ? "." : "·") : paint(color[a.type], "" + sym);
        }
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
