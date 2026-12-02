import player.Hero;
import world.Game;
import ui.*;
import java.util.Random;

// Void Dungeon Starts Here 
public class Main {
    public static void main(String[] args) {
        // Quick Setup 
        boolean plain = false, lines = false;
        for (String arg : args) {
            if (arg.equals("--plain")) plain = true;
            else if (arg.equals("--lines")) lines = true;
        }
        Term.setup(plain, lines);
        run();
    }

    // Game Loop (also started by the web version, see web/)
    static void run() {
        while (MenuScreen.title()) {
            Hero hero = MenuScreen.chooseHero();
            if (hero == null) continue;
            Game game = new Game(new Random(), hero);
            if (new GameScreen(game).play()) MenuScreen.ending(game);
        }
    }
}
