# Void-Dungeon Team Guide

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

## Quick Presentation Roles 

1. [Seng] Introduction about Void Dungeon 
2. [Seng] World Building & Terminal UI
3. [Nett] Items & Loot
4. [Sak] Heroes & Enemies 
5. [Zana] Fighting Mechanic
6. [Seng] Summary

7. [Sak or Nett] Demo

8. Q&A