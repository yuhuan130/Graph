package core;

import tileengine.TERenderer;
import tileengine.TETile;
import tileengine.Tileset;

import java.util.Random;

public class Main {

    private static final int WIDTH = 50;
    private static final int HEIGHT = 50;

    public static void main(String[] args) {

        Random r = new Random(82731);
        System.out.println(r.nextInt());
        System.out.println(r.nextInt());
        System.out.println(r.nextInt());
        System.out.println(r.nextInt());

        r = new Random(82731);
        System.out.println(r.nextInt());


        TERenderer ter = new TERenderer();
        ter.initialize(WIDTH, HEIGHT);

// Create and fill grid of tiles (all null to begin with).
// Omitted: Code to fill the grid with tiles.
        TETile[][] world = new TETile[WIDTH][HEIGHT];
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
