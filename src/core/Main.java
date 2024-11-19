package core;

import tileengine.TERenderer;
import tileengine.TETile;
import tileengine.Tileset;

import java.util.Random;

public class Main {

    private static final int WIDTH = 50;
    private static final int HEIGHT = 50;

    public static void main(String[] args) {

        TERenderer ter = new TERenderer();
        ter.initialize(WIDTH, HEIGHT);
        TETile[][] world = new World(WIDTH, HEIGHT, 1000).ourWorld;

        for (int x = 0; x < WIDTH; x++) {
            for (int y = 0; y < HEIGHT; y++) {
                world[x][y] = Tileset.WALL;
            }
        }

        /*  Start from drawing a hallway through our the world
        world[0][1] = Tileset.WALL;     // The # sign.
        world[3][0] = Tileset.FLOWER;   // The pink flower.
        world[2][2] = Tileset.MOUNTAIN; // The gray triangle.*/
// Draw the 2D grid to the screen. Call this every time you re-draw the world.
        ter.renderFrame(world);
    }
}
