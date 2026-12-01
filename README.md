# Void-Dungeon

Void-Dungeon is a small dungeon crawler that runs in the terminal. You pick a hero, walk through 13 connected areas, fight monsters, spend your gold at the Sacred Exchange, and try to beat the Void Dragon waiting at the far end. It is written in plain Java, with no libraries.

You need JDK 17 or newer.

## Running it

On Mac or Linux, run `./run.sh`. On Windows, double-click `run.bat`.

A few options can go after the command, for example `./run.sh --plain`:

- `--plain` turns off colors and uses simple characters. The game switches to this by itself if your console cannot draw the block characters.
- `--lines` makes you type a key and press Enter instead of reacting to single key presses.
- `--seed 5` gives you the same dungeon every time, which is useful when testing.

## How to play

Keys work instantly, so you never need to press Enter. If the console cannot do that (some IDE consoles, or Windows without PowerShell), the game notices and asks for Enter after each input. In that mode you can type several keys at once, like `wwdd`.

While walking, use `w a s d` or the arrow keys. Press `i` for the inventory, `?` for help and `q` to quit. Walking into something uses it: `M` is an enemy, `C` is a chest, `SS` is the Sacred Exchange shop, `RR` is the Lost Realm and `DD` is the Void Dragon. The gaps in the wall are doors, and the small map on the right shows all 13 areas.

In a fight, press `1` to attack, `2` or `3` for your two skills, `4` to defend, and `i` or `5` to pick a potion. You cannot change gear in the middle of a fight, and you cannot run away.

In the inventory, pick a numbered item to equip a weapon or armor, or to drink a potion. Use `n` and `b` to change pages and `q` to close it. In the shop, type the number of the item you want and press Enter on its own to leave. Things you buy go into your inventory but are not equipped for you.

## The rules

**Heroes.** The Warrior has 150 base HP and is built to take hits. The Mage has 100 HP and 120 MP, with cheaper and stronger spells. The Rogue gets an extra 10 percent chance to land a critical hit. Starting armor adds its own HP and defense, and the Mage robes give +3 defense and +20 HP.

**Inventory.** Your starting gear and everything you find or buy stays in the inventory, and nothing is equipped automatically. Every potion is its own row, and choosing it drinks it. Armor changes your maximum HP, but putting it on does not heal you.

**Fighting.** You and the enemy take turns. Defending doubles your defense against the next hit and also restores something: 12 HP for the Warrior, 15 MP for the Mage, or 5 HP and 5 MP for the Rogue. Skills are based on a normal attack roll, so your weapon and critical hits matter for them too. The hero selection screen shows each skill's mana cost and damage.

**Potions.** There are four kinds. The Healing Potion gives 110 HP, the Mana Potion gives 60 MP, the Mixed Potion gives 75 HP and 30 MP, and the Great Potion gives 140 HP and 55 MP. Chests mostly drop the Mixed and single-stat ones, and Great Potions are rare. The Sacred Exchange sells all four.

**Loot.** A chest holds a potion 28 percent of the time, a weapon 8 percent, armor 8 percent, and only gold the other 56 percent. Gear from chests stops at tier 3, and the Sacred Exchange is the only place to get tier 4. Normal enemies give gold and XP but never drop equipment.

**Progress.** Each level needs 1.5 times the XP of the one before. Leveling up gives +25 HP, +15 MP, +4 attack, +2 defense and a full refill. The Lost Realm can be used once and gives +30 max HP, +10 max MP and a full refill.

**Enemies.** They get tougher the further you are from the start. The Skeleton guards when hurt, the Cyclops heals itself, the Blaze hits wildly, and the Void Guardian lands crits often and also guards when hurt. The Void Dragon warns you before its Flame Breath, which comes every third turn, or every second turn once it drops below half HP.

## Where things live

```
src/
  Main.java            starts the game and reads the options
  world/               the dungeon itself
    Game.java            builds the dungeon, handles walking, chests, the shop, the Lost Realm and each combat round
    WorldMap.java        the layout of the 13 areas and how far each one is from the start
    Area.java            a single area: walls, doors, fixed room layouts and what stands where
  player/              the hero you control
    Player.java          inventory, equipped gear, mana, XP and levels
    Hero.java            the three classes with their stats and starting gear
    Skill.java           mana cost and damage for one skill
  fighting/            everything that takes part in a fight
    Fighter.java         shared base of the player and enemies: damage, defense and healing
    Enemy.java           the four enemy kinds and how each one acts
    Boss.java            the Void Dragon and its Flame Breath
    Dice.java            small helpers for chance and random variation
  materials/           the things you carry
    Item.java            base class for the three below
    Weapon.java
    Armor.java
    Potion.java
  looting/             where items come from
    Loot.java            the four gear tiers, potion odds, chest contents and shop stock
    Treasure.java        a small holder for what a chest contains
  ui/                  what the player sees, with no game rules in it
    Term.java            colors, bars, drawing and reading single key presses
    Menu.java            title screen, hero selection and the ending
    RoomScreen.java      the main screen with status bar, room, minimap and rewards
    CombatScreen.java    the fight screen
    InventoryScreen.java inventory, potion picker and the Sacred Exchange
test/
  FeatureTest.java     quick checks for potions, Guard, the Mage and loot rates
  BalanceTest.java     bots play full games to compare the heroes
```

The one rule is that `ui` can use the game packages but the game packages never use `ui`. That is why the balance test can play whole games without drawing anything. When you add a feature, change the rules in the right package first, then show it in one screen under `ui`.

When you add a new class, put it in the folder that matches what it is. If none of them fit, that is usually a sign you need a new folder rather than a bigger one.

## Testing

Run `./test.sh` (or `test.bat` on Windows) for the feature checks. Add a number to also run the balance bots, for example `./test.sh 1000` plays 1000 games for each hero and strategy.

The balance run is a simulation, not proof that every hero is equally strong. Compare all four strategies after any change and look for big gaps between heroes. Skipping fights should always stay a poor plan, because kills are the main source of XP and gold.

If you need to adjust numbers, enemy stats live in `Enemy`, the dragon in `Boss`, heroes in `Hero`, skills in `Skill`, level ups in `Player.gainXp`, chest and shop contents in `Loot`, potion types in `Potion`, and damage blocking in `Fighter.takeDamage`.

Please do not raise chest gear drop rates to rescue a weak build. That makes the Sacred Exchange pointless again. Tune enemy rewards, shop prices and boss toughness instead.

## Troubleshooting

If colors or symbols look wrong, run with `--plain`. If colors do not show or the screen never clears, you are probably in an IDE console, so try a real terminal such as Windows Terminal, cmd or macOS Terminal. If every key needs Enter, that is the same cause, and you can either switch terminals or just play with Enter.
