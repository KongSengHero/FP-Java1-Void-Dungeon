# Void-Dungeon

Void-Dungeon is a small dungeon crawler that runs in the terminal. You pick a hero, walk through 12 connected rooms, fight monsters, spend your gold at the Sacred Exchange, and try to beat the Void Dragon waiting at the far end. It is written in plain Java, with no libraries.

You need JDK 17 or newer.

## Running it

On Mac or Linux, run `./run.sh`. On Windows, double-click `run.bat`.

A few options can go after the command, for example `./run.sh --plain`:

- `--plain` turns off colors and uses simple characters. The game switches to this by itself if your console cannot draw the block characters.
- `--lines` makes you type a key and press Enter instead of reacting to single key presses.

## Playing in the browser

`web/` holds a browser version that needs no install: the same Java code, compiled to JavaScript with TeaVM and shown in an xterm.js terminal. `web/site/` is a finished static site, so Vercel (or any static host) serves it as is: `vercel.json` points Vercel at that folder and has no build step.

To run it on your own computer, start a small web server from the project folder, then open http://localhost:8765 (stop it with Ctrl+C). The page loads xterm.js from the internet, so you need to be online.

```
python -m http.server 8765 -d web/site
```

No Python? `npx serve web/site` does the same with Node.

To put it online, push the repo, then in Vercel choose Add New → Project, import the repo and press Deploy. No settings are needed, and Vercel gives you a public link anyone can play.

After changing the game, rebuild the site (needs Maven) and commit the new `web/site/game.js`:

```
mvn -f web/pom.xml package
```

Only two files are web-only: `web/java/WebMain.java` (the browser entry point) and `web/java/ui/WebKeys.java` (key presses from the page). Everything else comes from `src/`. Keep `src/` to classes TeaVM supports; for example it has no `Scanner`, which is why `Term` reads input with a `BufferedReader`.

## How to play

Keys work instantly, so you never need to press Enter. That comes from the optional file `src/ui/InstantKeys.java`: without it, or when the console cannot do it (some IDE consoles, or Windows without PowerShell), the game asks for Enter after each input. In that mode you can type several keys at once, like `wwdd`.

While walking, use `w a s d` or the arrow keys. Press `e` for the inventory, `f` for help and `q` to quit. Walking into something uses it: `E` is an enemy, `C` is a chest, `SS` is the Sacred Exchange shop, `RR` is the Lost Realm and `DD` is the Void Dragon. The gaps in the wall are doors, and the small map on the right shows every area with the same letters (`S` is the start, a number is how many enemies and chests are left).

In a fight, press `1` to attack, `2` or `3` for your two skills, `4` to defend, and `e` or `5` to pick a potion. You cannot change gear in the middle of a fight, and you cannot run away.

In the inventory, pick a numbered item to equip a weapon or armor, or to drink a potion. Use `n` and `b` to change pages and `q` to close it. In the shop, type the number of the item you want and press Enter on its own to leave. Things you buy go into your inventory but are not equipped for you.

## The rules

**Heroes.** The Warrior has 140 base HP and is built to take hits. The Mage has 100 HP and 120 MP, with cheaper and stronger spells. The Rogue gets an extra 10 percent chance to land a critical hit. Starting armor adds its own HP and defense, and the Mage robes give +3 defense and +20 HP.

**Inventory.** Your starting gear and everything you find or buy stays in the inventory, and nothing is equipped automatically. Every potion is its own row, and choosing it drinks it. Armor changes your maximum HP, but putting it on does not heal you.

**Fighting.** You and the enemy take turns. Defending doubles your defense against the next hit and also restores something: 8 HP for the Warrior, 15 MP for the Mage, or 5 HP and 5 MP for the Rogue. Skills are based on a normal attack roll, so your weapon and critical hits matter for them too. The hero selection screen shows each skill's mana cost and damage. For example, (1.75x ATK + 18 bonus damage) x (0.80 to 1.20) means the attack roll is multiplied and the bonus added, then the total is multiplied by a random number in that range.

**Potions.** There are four kinds. The Healing Potion gives 110 HP, the Mana Potion gives 60 MP, the Mixed Potion gives 75 HP and 30 MP, and the Great Potion gives 140 HP and 55 MP. Chests mostly drop the Mixed and single-stat ones, and Great Potions are rare. The Sacred Exchange sells all four, plus two boost potions only found there: the Damage Potion (+3 attack) and the Defense Potion (+3 defense). Their boost is permanent and works in or out of a fight.

**Loot.** A chest holds a potion 28 percent of the time, a weapon 8 percent, armor 8 percent, and only gold the other 56 percent. Gear comes in three tiers after your starting gear: Iron, Obsidian and Void, and each one beats the one before. Chests give Iron near the start and Obsidian from 4 steps away; Void gear is only sold at the Sacred Exchange. Every shop has a 10 percent chance per gear slot to sell Void gear and a 20 percent chance to sell Obsidian, however close it is to the start. Otherwise the shop sells Iron, Obsidian from 5 steps away and Void from 7. Chest and shop gear is named for your hero: the Warrior finds claymores, the Mage wands and robes, and the Rogue daggers and cloaks. Normal enemies give gold and XP but never drop equipment.

**Progress.** Each level needs 1.5 times the XP of the one before. Leveling up gives +25 HP, +15 MP, +4 attack, +2 defense and a full refill. The Lost Realm can be used once and gives +30 max HP, +10 max MP and a full refill.

**Enemies.** They get tougher the further you are from the start. The Skeleton guards when hurt, the Cyclops heals itself, the Blaze hits wildly, and the Void Guardian lands crits often and also guards when hurt. The Void Dragon warns you before its Flame Breath, which comes every third turn, or every second turn once it drops below half HP.

## Drawing your own maps

The big maps are in `src/world/Worlds.java` (`MAPS`); every game picks one at random. Each area on it gets a random room from the list for its letter: `START`, `NORMAL`, `SHOP` (H), `REALM` (R) or `BOSS` (D). Rooms are drawn with the same tiles you see on screen (`▒▒` wall, `· ` floor, `░░` door, `E` enemy, `C` chest, `DD`, `SS`, `RR`, `@` where you appear when entering the room, and two spaces for empty space around a room that is not a rectangle), with doors on all four sides; doors that lead nowhere become wall.

To make a new room, open `tools/map-maker.html` in a browser. It builds a room from noise (maze or cave style, rectangle or random shape, any size, a random number of enemies and chests in the range you pick), and **Copy Java** gives you the text to paste into the right list. The drawings are not checked by the game, so a wrong tile or a missing `@` crashes it: play every new room once.

## Where things live

```
src/
  Main.java            starts the game and reads the options
  world/               the dungeon itself
    Game.java            builds the dungeon from Worlds, measures distances, handles walking, chests, the shop and the Lost Realm, and starts and ends fights
    Worlds.java          the fixed big map and the drawn room lists for each kind of area
    Area.java            one room, read from its drawing
  player/              the hero you control
    Player.java          inventory, equipped gear, mana, XP and levels
    Hero.java            the three classes with their stats and starting gear
    Skill.java           mana cost and damage for one skill
  fighting/            everything that takes part in a fight
    Fighter.java         shared base of the player and enemies: damage, defense and healing
    Enemy.java           the four enemy kinds and how each one acts
    Boss.java            the Void Dragon and its Flame Breath
    Fight.java           one fight: the player's four actions and the enemy's answer each round
    Dice.java            small helpers for chance and random variation
  materials/           the things you carry
    Item.java            base class for the three below
    Weapon.java
    Armor.java
    Potion.java
    Gear.java            every fixed weapon and armor with its stats, for each hero (edit numbers here)
  looting/             where items come from
    Loot.java            potion odds, chest contents and which gear tier the shop sells
    Treasure.java        a small holder for what a chest contains
  ui/                  what the player sees, with no game rules in it
    Term.java            colors, bars, drawing the screen and reading keys (typed, then Enter)
    InstantKeys.java     optional, made with AI: reads single key presses so Enter is not needed
    MenuScreen.java      title screen, hero selection and the ending
    GameScreen.java      the main screen with status bar, room, minimap and rewards
    FightingScreen.java  the fight screen
    InventoryScreen.java inventory, equipping gear and drinking potions
    PotionScreen.java    the potion picker used in a fight
    ShopScreen.java      the Sacred Exchange
    HelpScreen.java      the how-to-play screen
```

The one rule is that `ui` can use the game packages but the game packages never use `ui`. That keeps every game rule readable without any drawing code mixed in. When you add a feature, change the rules in the right package first, then show it in one screen under `ui`.

When you add a new class, put it in the folder that matches what it is. If none of them fit, that is usually a sign you need a new folder rather than a bigger one.

## Tools

`tools/map-maker.html` makes new rooms from noise. Open it in any browser; it needs no install.

## Troubleshooting

If colors or symbols look wrong, run with `--plain`. If colors do not show or the screen never clears, you are probably in an IDE console, so try a real terminal such as Windows Terminal, cmd or macOS Terminal. If every key needs Enter, that is the same cause, and you can either switch terminals or just play with Enter.
