package core;

import tileengine.TETile;
import tileengine.Tileset;

import java.util.Random;

public class World {
    TETile[][] ourWorld;
    Random r;
    int saturation;
    int occupied;

    public World(int width, int height, int seed) {
        ourWorld = new TETile[width][height];
        r = new Random(seed);
        occupied = 0;
        saturation = 0;

        fillEmpty();
        generateRooms();
        generatePaths();
    }

    private void fillEmpty() {
        for (int x = 0; x < ourWorld.length; x++) {
            for (int y = 0; y < ourWorld[0].length; y++) {
                ourWorld[x][y] = Tileset.NOTHING;
            }
        }
    }
    /**
     * Use r.nextInt to choose which place we want to create a new room
     */
    private void generateRooms() {

    }

    /**
     *
     */
    private void generateSizes() {

    }

    private void generatePaths() {

    }

    private int XYtoInt(int x, int y) {
        return 0;
    }
}
