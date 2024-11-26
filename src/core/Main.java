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


    public static void main(String[] args) {
        MainMenu.displayMainMenu();
        while (true) {
            if (StdDraw.hasNextKeyTyped()) {
                char input = StdDraw.nextKeyTyped();
                if (input == 'N' || input == 'n') {
                    createWorld();
                } else if (input == 'L' || input == 'l') {

                } else if (input == 'Q' || input == 'q') {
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
