package core;

import tileengine.TERenderer;
import tileengine.TETile;
import edu.princeton.cs.algs4.StdDraw;


import java.util.Random;

public class Main {

    private static final int WIDTH = 90;
    private static final int HEIGHT = 45;

    public static void main(String[] args) {
        MainMenu.displayMainMenu();
        while (true) {
            if (StdDraw.hasNextKeyTyped()) {
                char input = StdDraw.nextKeyTyped();
                if (input == 'N' || input == 'n') {
                    Random r = new Random();
                    TERenderer ter = new TERenderer();
                    ter.initialize(WIDTH, HEIGHT);
                    TETile[][] world = new World(WIDTH, HEIGHT, r.nextInt()).ourWorld;
                    ter.renderFrame(world);
                } else if (input == 'L' || input == 'l') {

                } else if (input == 'Q' || input == 'q') {
                    System.exit(0);
                }
            }
        }
    }
}
