import fighting.Boss;
import fighting.Enemy;
import materials.Item;
import materials.Potion;
import player.Hero;
import player.Player;
import player.Skill;

import world.Area;
import world.Game;

import java.util.*;

// Balance test: a bot plays whole games with 5 different plans and prints how often
// each plan wins with each hero. Run it with test/run-tests.bat or test/run-tests.sh,
// optionally with the number of games per plan and hero, for example  test/run-tests.bat 100
//   1 straight to the boss    2 only chests    3 only enemies
//   4 chests and enemies      5 chests, enemies and the shop
// The bot heals below 40% HP, defends before Flame Breath, otherwise uses its strongest
// affordable move, equips every upgrade, and never uses the Lost Realm or mana potions.
// Damage rolls are not seeded, so results move by a few percent between runs.
public class BalanceTest {
    static final String[] PLANS = { "", "1 straight to boss", "2 only chests", "3 only enemies", "4 chests + enemies", "5 chests + enemies + shop" };
    static final int AVOID = 500; // path cost of walking through an object the plan does not want

    final Game g;
    final int plan;
    int forcedFights, forcedChests, fights, chests;
    String diedTo = "";

    BalanceTest(Game g, int plan) { this.g = g; this.plan = plan; }

    boolean wanted(char ch) {
        if (plan == 2) return ch == 'C';
        if (plan == 3) return ch == 'E';
        if (plan >= 4) return ch == 'E' || ch == 'C';
        return false;
    }

    void run() {
        int guard = 0;
        while (!g.gameOver && !g.won && guard++ < 200) {
            if (!goTo(this::wanted)) break; // nothing wanted is left
        }
        if (plan == 5 && !g.gameOver) goTo(ch -> ch == 'S');
        for (int i = 0; i < 50 && !g.gameOver && !g.won; i++) goTo(ch -> ch == 'D');
    }

    // Finds the cheapest path (Dijkstra over every room) to the nearest tile the test likes,
    // then walks it. Returns false if no such tile exists. Stops early after any interaction.
    boolean goTo(java.util.function.Predicate<Character> goal) {
        Map<Long, Long> prev = new HashMap<>();
        Map<Long, Integer> prevDir = new HashMap<>();
        Map<Long, Integer> cost = new HashMap<>();
        PriorityQueue<long[]> queue = new PriorityQueue<>(Comparator.comparingLong(x -> x[0]));
        long start = id(g.areaRow, g.areaCol, g.playerRow, g.playerCol);
        cost.put(start, 0);
        queue.add(new long[] { 0, start });
        long found = -1;
        while (!queue.isEmpty()) {
            long[] top = queue.poll();
            long s = top[1];
            if (top[0] > cost.get(s)) continue;
            int[] p = decode(s);
            if (s != start && goal.test(g.areas[p[0]][p[1]].grid[p[2]][p[3]])) { found = s; break; }
            char here = g.areas[p[0]][p[1]].grid[p[2]][p[3]];
            if (s != start && "DSR".indexOf(here) >= 0) continue; // not a goal: cannot walk through
            for (int d = 0; d < 4; d++) {
                char[][] grid = g.areas[p[0]][p[1]].grid;
                int r = p[2] + Game.DR[d], c = p[3] + Game.DC[d];
                if (r < 0 || r >= grid.length || c < 0 || c >= grid[r].length) continue;
                char ch = grid[r][c];
                long next;
                int step = 1;
                if (ch == '+') {
                    Area a = g.areas[p[0] + Game.DR[d]][p[1] + Game.DC[d]];
                    next = id(p[0] + Game.DR[d], p[1] + Game.DC[d], a.spawnRow, a.spawnCol);
                } else if (ch == '#' || ch == ' ') {
                    continue;
                } else {
                    next = id(p[0], p[1], r, c);
                    if ((ch == 'E' || ch == 'C') && !goal.test(ch)) step = AVOID;
                }
                int nc = cost.get(s) + step;
                if (nc < cost.getOrDefault(next, Integer.MAX_VALUE)) {
                    cost.put(next, nc);
                    prev.put(next, s);
                    prevDir.put(next, d);
                    queue.add(new long[] { nc, next });
                }
            }
        }
        if (found < 0) return false;
        Deque<Integer> moves = new ArrayDeque<>();
        for (long s = found; s != start; s = prev.get(s)) moves.addFirst(prevDir.get(s));
        for (int d : moves) {
            int ar = g.areaRow, ac = g.areaCol, r = g.playerRow, c = g.playerCol;
            char ahead = g.areas[ar][ac].grid[r + Game.DR[d]][c + Game.DC[d]];
            g.move(d);
            if (g.fight != null) { fights++; if (!wanted(ahead) && ahead != 'D') forcedFights++; fight(); }
            if (g.lastChest != null) { chests++; if (!wanted('C')) forcedChests++; g.lastChest = null; equipBest(); }
            if (g.inShop) { if (plan == 5) shop(); g.inShop = false; }
            if (g.gameOver || g.won) return true;
            if (g.areaRow == ar && g.areaCol == ac && g.playerRow == r && g.playerCol == c) return true; // interacted: plan again
        }
        return true;
    }

    // A sensible player: heal below 40% HP, defend before Flame Breath, otherwise the strongest affordable move.
    void fight() {
        Player p = g.player;
        Enemy e = g.fight.enemy;
        while (!g.fight.isOver()) {
            int potion = bestHealing(p);
            if (p.hp < p.maxHp * 0.4 && potion >= 0) { g.fight.drinkPotion(potion); continue; }
            if (e instanceof Boss b && b.heavyNext) { g.fight.defend(); continue; }
            int best = -1;
            double bestPower = p.getAttack();
            for (int i = 0; i < 2; i++) {
                Skill s = p.hero.skills[i];
                double power = p.getAttack() * s.multiplier + s.bonus + p.getDefense() * s.defenseScale;
                if (p.mana >= s.mana && power > bestPower) { best = i; bestPower = power; }
            }
            if (best >= 0) g.fight.useSkill(best); else g.fight.attack();
        }
        if (p.isDead()) diedTo = e instanceof Boss ? "boss" : "enemy";
        g.endFight();
    }

    static int bestHealing(Player p) {
        int best = -1, most = 0;
        for (int i = 0; i < p.inventory.size(); i++) {
            if (p.inventory.get(i) instanceof Potion pot && pot.healHp > most && p.canUsePotion(i)) { best = i; most = pot.healHp; }
        }
        return best;
    }

    void equipBest() {
        Player p = g.player;
        for (boolean changed = true; changed; ) {
            changed = false;
            for (int i = 0; i < p.inventory.size(); i++) {
                if (p.inventory.get(i).isUpgradeFor(p)) { p.equipItem(i); changed = true; }
            }
        }
    }

    // Buy every affordable gear upgrade, then spend the rest on Healing Potions.
    void shop() {
        List<Item> stock = g.currentArea().shopStock;
        for (int i = stock.size() - 1; i >= 0; i--) {
            Item it = stock.get(i);
            if (!(it instanceof Potion) && it.isUpgradeFor(g.player) && g.player.gold >= it.price) { g.buy(i); equipBest(); }
        }
        int healing = -1;
        for (int i = 0; i < stock.size(); i++) if (stock.get(i).name.equals("Healing Potion")) healing = i;
        while (healing >= 0 && g.buy(healing)) { }
    }

    static long id(int ar, int ac, int r, int c) { return ((ar * 5L + ac) * 64 + r) * 64 + c; }
    static int[] decode(long id) { return new int[] { (int) (id / 64 / 64 / 5), (int) (id / 64 / 64 % 5), (int) (id / 64 % 64), (int) (id % 64) }; }

    public static void main(String[] args) {
        int games = args.length > 0 ? Integer.parseInt(args[0]) : 300;
        System.out.println(games + " games per plan and hero");
        System.out.printf("%-26s %-8s %5s %8s %8s %6s %7s %7s%n", "plan", "hero", "win%", "diedBoss", "diedEnemy", "level", "fights", "forced");
        for (int plan = 1; plan <= 5; plan++) {
            for (Hero hero : Hero.ALL) {
                int wins = 0, boss = 0, enemy = 0, level = 0, fights = 0, forced = 0;
                for (int seed = 0; seed < games; seed++) {
                    Game g = new Game(new Random(seed * 7919L + 13), hero);
                    BalanceTest bot = new BalanceTest(g, plan);
                    bot.run();
                    if (g.won) wins++;
                    if (bot.diedTo.equals("boss")) boss++;
                    if (bot.diedTo.equals("enemy")) enemy++;
                    level += g.player.level;
                    fights += bot.fights;
                    forced += bot.forcedFights + bot.forcedChests;
                }
                System.out.printf("%-26s %-8s %4d%% %8d %8d %6.1f %7.1f %7.1f%n", PLANS[plan], hero.name,
                        100 * wins / games, boss, enemy, level / (double) games, fights / (double) games, forced / (double) games);
            }
        }
    }
}
