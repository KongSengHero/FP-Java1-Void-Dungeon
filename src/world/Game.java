package world;

import fighting.Boss;
import fighting.Enemy;
import fighting.Fight;
import looting.Loot;
import looting.Treasure;
import materials.Item;
import materials.Potion;
import player.Hero;
import player.Player;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Random;

// The whole game state and rules: building the dungeon from the drawings in Worlds, walking,
// chests, the shop, the Lost Realm, and starting and ending fights
// (the rounds themselves are in fighting.Fight).
public class Game {
    public static final int SIZE = 5; // the big map is 5 x 5 areas

    // Directions: 0 = north, 1 = east, 2 = south, 3 = west (row and column change for each).
    public static final int[] DR = { -1, 0, 1, 0 };
    public static final int[] DC = { 0, 1, 0, -1 };

    private final Random rnd;
    public final Player player;
    public final String[] map; // the big map picked for this game, from Worlds.MAPS
    public final Area[][] areas = new Area[SIZE][SIZE];
    public final int[][] dist = new int[SIZE][SIZE]; // steps from the start area (farther = harder)
    public int startRow, startCol; // the S area, where the game starts

    public int areaRow, areaCol; // which area the player is in
    public int playerRow, playerCol; // where the player stands inside that area
    public final boolean[][] visited = new boolean[SIZE][SIZE];

    public boolean inShop = false;
    public boolean gameOver = false;
    public boolean won = false;
    public int kills = 0;

    // One-time results the screen shows after a step, then clears.
    public String lastMessage = "";
    public Treasure lastChest = null; // the chest just opened, or null

    public Fight fight = null; // the current fight, or null
    private int fightRow, fightCol; // where that enemy stands

    // Builds the dungeon: picks one big map from Worlds, then every area on it gets a
    // random room from the list for its letter. Everything is already drawn, so nothing is placed here.
    public Game(Random rnd, Hero hero) {
        this.rnd = rnd;
        player = new Player(hero);
        map = Worlds.MAPS[rnd.nextInt(Worlds.MAPS.length)];
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (!isArea(r, c))
                    continue;
                String[][] list = Worlds.roomsFor(map[r].charAt(c));
                boolean[] doors = new boolean[4]; // true = an area lies on that side
                for (int d = 0; d < 4; d++)
                    doors[d] = isArea(r + DR[d], c + DC[d]);
                areas[r][c] = new Area(list[rnd.nextInt(list.length)], doors);
                if (map[r].charAt(c) == 'S') {
                    startRow = r;
                    startCol = c;
                }
            }
        }
        measureDistances();

        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (map[r].charAt(c) == 'H')
                    areas[r][c].shopStock = Loot.shopStock(hero, dist[r][c], rnd);
            }
        }

        enter(startRow, startCol);
    }

    // True if this big map cell exists and is an area.
    public boolean isArea(int r, int c) {
        return r >= 0 && r < SIZE && c >= 0 && c < SIZE && map[r].charAt(c) != '#';
    }

    // Breadth-first search: walks out from the start area one step at a time and
    // writes down how many steps each area is from the start.
    private void measureDistances() {
        for (int[] row : dist)
            Arrays.fill(row, -1);
        ArrayDeque<int[]> queue = new ArrayDeque<int[]>();
        dist[startRow][startCol] = 0;
        queue.add(new int[] { startRow, startCol });
        while (!queue.isEmpty()) {
            int[] current = queue.poll();
            for (int d = 0; d < 4; d++) {
                int nr = current[0] + DR[d];
                int nc = current[1] + DC[d];
                if (isArea(nr, nc) && dist[nr][nc] == -1) {
                    dist[nr][nc] = dist[current[0]][current[1]] + 1;
                    queue.add(new int[] { nr, nc });
                }
            }
        }
    }

    public Area currentArea() {
        return areas[areaRow][areaCol];
    }

    // Puts the player on the '@' of the area at this big map cell.
    private void enter(int r, int c) {
        areaRow = r;
        areaCol = c;
        visited[r][c] = true;
        playerRow = currentArea().spawnRow;
        playerCol = currentArea().spawnCol;
    }

    // Tries to walk one step. d = 0 north, 1 east, 2 south, 3 west.
    public void move(int d) {
        if (gameOver || won || fight != null)
            return;
        Area area = currentArea();
        int newRow = playerRow + DR[d];
        int newCol = playerCol + DC[d];
        char spot = area.grid[newRow][newCol];

        if (spot == '.') {
            playerRow = newRow;
            playerCol = newCol;
        } else if (spot == '+') {
            // Through the door into the next area in that direction.
            enter(areaRow + DR[d], areaCol + DC[d]);
        } else if (spot != '#' && spot != ' ') {
            interact(area, spot, newRow, newCol);
        }
    }

    // The player walked into something: start a fight, open a chest, enter the shop
    // or the Lost Realm. Enemies and chests are rolled now; farther areas give stronger ones.
    private void interact(Area area, char spot, int r, int c) {
        int distance = dist[areaRow][areaCol];
        if (spot == 'E')
            startFight(Enemy.create(distance, rnd), r, c);
        else if (spot == 'D')
            startFight(new Boss(), r, c);
        else if (spot == 'C')
            openChest(Loot.rollChest(player.hero, distance, rnd), area, r, c);
        else if (spot == 'S')
            inShop = true;
        else if (spot == 'R' && !area.realmUsed) {
            area.realmUsed = true;
            player.enterLostRealm();
            lastMessage = "The Lost Realm grants +30 max HP and +10 max MP, and restores you fully.";
        }
    }

    private void startFight(Enemy enemy, int r, int c) {
        fight = new Fight(player, enemy);
        fightRow = r;
        fightCol = c;
    }

    // Called once the fight is over. If the enemy died: give gold and XP and remove it.
    // Killing the boss wins the game; dying ends it.
    public void endFight() {
        Enemy enemy = fight.enemy;
        fight = null;
        if (player.isDead()) {
            gameOver = true;
            return;
        }
        player.gold += enemy.goldReward;
        player.gainXp(enemy.xp);
        if (enemy instanceof Boss) {
            won = true;
        } else {
            currentArea().grid[fightRow][fightCol] = '.';
            kills++;
        }
    }

    // Gives the player the gold and item of the chest and removes the chest.
    private void openChest(Treasure treasure, Area area, int r, int c) {
        player.gold += treasure.gold;
        if (treasure.item != null)
            player.inventory.add(treasure.item);
        lastChest = treasure;
        area.grid[r][c] = '.';
    }

    // Buys the shop item at this position. Returns false if there is not enough gold.
    // Gear is sold only once; potions are not.
    public boolean buy(int index) {
        Area area = currentArea();
        Item item = area.shopStock.get(index);
        if (player.gold < item.price)
            return false;
        player.gold -= item.price;
        player.inventory.add(item);
        if (!(item instanceof Potion))
            area.shopStock.remove(index);
        return true;
    }
}
