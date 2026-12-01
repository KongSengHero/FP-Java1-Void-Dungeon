# Void-Dungeon Team Guide

This started as a four person exercise: the structure of every class was given, and each of us filled in the logic. That work is done and the game is finished and playable. This guide now records who built what, how the code is laid out, and what each of us should be ready to explain in the demo.

## Who built what

| Member | Classes written | Screens owned |
| :--- | :--- | :--- |
| Seng | Worlds, Area, Game, Fight | Main, MenuScreen, GameScreen, HelpScreen |
| Zana | Dice, Fighter, Player | FightingScreen |
| Sak | Skill, Hero, Enemy, Boss | the hero selection part of MenuScreen, plus the README |
| Nett | Item, Weapon, Armor, Potion, Gear, Loot | InventoryScreen, PotionScreen, ShopScreen |

Treasure is a tiny data class and does not belong to anyone in particular. Term.java (colors, drawing the screen, reading typed keys) is ours. InstantKeys.java was made with AI so keys react without pressing Enter; it is optional (delete it and the game asks for Enter), and nobody presents it. The screens were handed to us finished, but each person still owns theirs, which means reading it, running it, and being able to say how it uses their classes.

## How the code is organized

The source used to be one big folder of model classes. It is now split by what the classes are about, so it is easier to find things and to work on one area without bumping into the others.

```
src/
  Main.java
  world/       Game, Worlds, Area              (Seng)
  player/      Player, Hero, Skill             (Zana and Sak)
  fighting/    Fighter, Enemy, Boss, Dice, Fight (Zana, Sak, Seng)
  materials/   Item, Weapon, Armor, Potion, Gear (Nett)
  looting/     Loot, Treasure                  (Nett)
  ui/          Term, InstantKeys (AI, optional), MenuScreen, GameScreen, HelpScreen, FightingScreen,
               InventoryScreen, PotionScreen, ShopScreen
```

One rule holds everything together: the `ui` folder may use the game folders, but the game folders never use `ui`. Nothing outside `ui` prints or reads input, so every rule can be tested without a screen.

When you write a new class, put it in the folder that matches its job. If you find yourself importing from a folder and it feels wrong, talk to the team before adding the import.

## Running

To play, double-click `run.bat` on Windows or run `./run.sh` on Mac and Linux. If the colors look wrong, add `--plain`.

To compile and run by hand:

```powershell
javac -encoding UTF-8 -d out -sourcepath src src/Main.java src/ui/InstantKeys.java
java -cp out Main
```

## What to be ready to explain in the demo

Seng should be able to describe how Game builds the dungeon and what happens when the player walks into a wall, a door, a chest or an enemy. Seng should also explain how each area on the fixed map in Worlds gets a room from its list, how the map maker builds rooms from noise, how the breadth first search measures distances, how Fight plays one round, and what GameScreen puts on the screen.

Zana should explain the damage formula in takeDamage and what guarding changes, how gainXp can level you up twice in one go, and how Dice.vary adds a little randomness.

Sak should explain how a Skill works out its damage, how Enemy.create picks an enemy kind from the distance to the start, and how the Void Dragon announces its Flame Breath and gets enraged at low HP.

Nett should explain the gear stats in Gear and how Loot picks a tier, how isUpgradeFor compares two pieces of gear, why potions stay in the shop while gear is sold once, and how InventoryScreen pages through the inventory.

Everyone should also be able to say in one sentence what the other three parts of the game do.

## Before the demo

- The game starts, and I can finish a fight, buy something and use the Lost Realm.
- I can explain every method that has my name on it without reading from the code.
