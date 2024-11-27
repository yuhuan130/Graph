package core;

import tileengine.TERenderer;
import tileengine.TETile;
import edu.princeton.cs.algs4.StdDraw;
import tileengine.Tileset;


import java.util.Random;

public class Main {

    public static final int WIDTH = 90;
    public static final int HEIGHT = 45;
    static TETile[][] world;
    static TERenderer ter = new TERenderer();;
    static Random r = new Random();
    static Avatar avt = null;
    static Enemy enm = null;
    static MusicPlayer musicPlayer;



    public static void main(String[] args) {
        // Initialize and play background music
        musicPlayer = new MusicPlayer("src/resources/music/menu_music.wav");
        musicPlayer.playLoop();

        MainMenu.displayMainMenu();

        while (true) {
            if (StdDraw.hasNextKeyTyped()) {
                char input = StdDraw.nextKeyTyped();
                if (input == 'N' || input == 'n') {
                    musicPlayer.stop(); // Stop menu music when starting a new game
                    createWorld();
                } else if (input == 'L' || input == 'l') {
                    // Load game logic (if any)
                } else if (input == 'Q' || input == 'q') {
                    musicPlayer.stop(); // Stop music when quitting
                    System.exit(0);
                }
                if (avt != null) {
                    avt.detectMove(input);
                    enm.chase();
                    ter.renderFrame(world);
                }
            }
        }
    }



    public static void createWorld() {
        ter.initialize(WIDTH, HEIGHT);
        World backEnd = new World(WIDTH, HEIGHT, r.nextInt());
        world = backEnd.ourWorld;
        avt = new Avatar(backEnd);
        enm = new Enemy(backEnd, avt);
        ter.renderFrame(world);
    }
}
