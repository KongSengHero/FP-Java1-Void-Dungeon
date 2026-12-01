package world;

import materials.Item;

import java.util.Arrays;
import java.util.List;

// One area of the dungeon: its room, read from a drawing in Worlds.
public class Area {
    // The tiles a room is drawn with (2 characters each, exactly as on screen),
    // and the one letter the game uses for each of them.
    private static final String[] DRAWN = { "▒▒", "· ", "░░", "E ", "C ", "DD", "SS", "RR", "@ ", "  " };
    private static final String LETTERS = "#.+ECDSR@ ";

    // The room, one letter per tile: '#' wall, '.' floor, '+' door, 'E' enemy, 'C' chest,
    // 'D' dragon, 'S' shop, 'R' Lost Realm, ' ' nothing (outside a room's shape). A beaten enemy or opened chest becomes '.'.
    public final char[][] grid;
    public int spawnRow = -1, spawnCol = -1; // the '@': where the player appears in this room
    public boolean realmUsed = false;
    public List<Item> shopStock; // what the shop sells (shop rooms only)

    // Reads the drawing 2 characters at a time and turns each tile into its letter.
    // doors[d] is true when an area lies on side d (0 north, 1 east, 2 south, 3 west);
    // a door on any other side becomes wall.
    public Area(String[] picture, boolean[] doors) {
        grid = new char[picture.length][];
        for (int r = 0; r < picture.length; r++) {
            grid[r] = new char[picture[r].length() / 2];
            for (int c = 0; c < grid[r].length; c++) {
                String tile = picture[r].substring(2 * c, 2 * c + 2);
                grid[r][c] = LETTERS.charAt(Arrays.asList(DRAWN).indexOf(tile));
                int side = r == 0 ? 0 : c == grid[r].length - 1 ? 1 : r == picture.length - 1 ? 2 : 3;
                if (grid[r][c] == '+' && !doors[side])
                    grid[r][c] = '#';
                if (grid[r][c] == '@') {
                    spawnRow = r;
                    spawnCol = c;
                    grid[r][c] = '.';
                }
            }
        }
    }

    // True if this letter is still somewhere in the room.
    public boolean has(char letter) {
        for (char[] line : grid) {
            if (new String(line).indexOf(letter) >= 0)
                return true;
        }
        return false;
    }

    // Number of enemies and chests still in this room.
    public int countObjects() {
        int count = 0;
        for (char[] line : grid) {
            for (char ch : line) {
                if (ch == 'E' || ch == 'C')
                    count++;
            }
        }
        return count;
    }
}
