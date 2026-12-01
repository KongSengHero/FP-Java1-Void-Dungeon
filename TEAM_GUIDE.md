# Void-Dungeon Team Guide

This started as a four person exercise: the structure of every class was given, and each of us filled in the logic. That work is done and the game is finished and playable. This guide now records who built what, how the code is laid out, and what each of us should be ready to explain in the demo.

## Who built what

| Member | Classes written | Screens owned |
| :--- | :--- | :--- |
| Seng | WorldMap, Area, Game | Main, Term, Menu, RoomScreen |
| Zana | Dice, Fighter, Player | CombatScreen |
| Sak | Skill, Hero, Enemy, Boss | the hero selection part of Menu, plus the README and the test list |
| Nett | Item, Weapon, Armor, Potion, Loot | InventoryScreen (inventory, potion picker, shop) |

Treasure is a tiny data class and does not belong to anyone in particular. The screens were handed to us finished, but each person still owns theirs, which means reading it, running it, and being able to say how it uses their classes.

## How the code is organized

The source used to be one big folder of model classes. It is now split by what the classes are about, so it is easier to find things and to work on one area without bumping into the others.

```
src/
  Main.java
  world/       Game, WorldMap, Area            (Seng)
  player/      Player, Hero, Skill             (Zana and Sak)
  fighting/    Fighter, Enemy, Boss, Dice      (Zana and Sak)
  materials/   Item, Weapon, Armor, Potion     (Nett)
  looting/     Loot, Treasure                  (Nett)
  ui/          Term, Menu, RoomScreen, CombatScreen, InventoryScreen
test/
  FeatureTest.java
  BalanceTest.java
```

One rule holds everything together: the `ui` folder may use the game folders, but the game folders never use `ui`. Nothing outside `ui` prints or reads input, so every rule can be tested without a screen.

When you write a new class, put it in the folder that matches its job. If you find yourself importing from a folder and it feels wrong, talk to the team before adding the import.

## Running and testing

To play, double-click `run.bat` on Windows or run `./run.sh` on Mac and Linux. If the colors look wrong, add `--plain`.

To test, run `test.bat` or `./test.sh`. That compiles everything and runs the feature checks. Give it a number, like `./test.sh 500`, to also have bots play that many games per hero and strategy and print the win rates. Run the balance check again after any change to numbers such as enemy stats, loot or skills.

To compile and run by hand:

```powershell
javac -d out -sourcepath src src/Main.java
java -cp out Main
```

## What to be ready to explain in the demo

Seng should be able to describe how Game builds the dungeon and what happens when the player walks into a wall, a door, a chest or an enemy. He should also explain how WorldMap finds the boss area with a breadth first search, and what RoomScreen puts on the screen.

Zana should explain the damage formula in takeDamage and what guarding changes, how gainXp can level you up twice in one go, and how Dice.vary adds a little randomness.

Sak should explain how a Skill works out its damage, how Enemy.create picks an enemy kind from the distance to the start, and how the Void Dragon announces its Flame Breath and gets enraged at low HP.

Nett should explain the gear tiers in Loot, how isUpgradeFor compares two pieces of gear, why potions stay in the shop while gear is sold once, and how InventoryScreen pages through the inventory.

Everyone should also be able to say in one sentence what the other three parts of the game do.

## Before the demo

- The game starts, and I can finish a fight, buy something and use the Lost Realm.
- The tests pass when I run them.
- I can explain every method that has my name on it without reading from the code.
