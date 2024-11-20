package core;

import tileengine.TETile;
import tileengine.Tileset;

import java.util.ArrayList;
import java.util.Random;

public class World {
    TETile[][] ourWorld;
    Random r;
    int WIDTH;
    int HEIGHT;
    int total;
    int occupied;
    ArrayList<Integer> roomCode;

    public World(int width, int height, int seed) {
        WIDTH = width;
        HEIGHT = height;
        ourWorld = new TETile[WIDTH][HEIGHT];
        roomCode = new ArrayList<>();
        r = new Random(seed);
        occupied = 0;
        total = WIDTH * HEIGHT;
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
        while (occupied < total / 1.25) {
            generateOneRoom();
        }
    }
    private void generateOneRoom() {
        int x = Math.floorMod(r.nextInt(), WIDTH);
        int y = Math.floorMod(r.nextInt(), HEIGHT);
        int roomX = roomLength();
        int roomY = roomLength();
        if (valid(x, y, roomX, roomY)) {
            for (int i = 0; i < roomX; i++) {
                for (int j = 0; j < roomY; j++) {
                    ourWorld[x + i][y + j] = Tileset.WALL;
                }
            }
            for (int i = 1; i < roomX - 1; i++) {
                for (int j = 1; j < roomY - 1; j++) {
                    ourWorld[x + i][y + j] = Tileset.FLOOR;
                }
            }
            roomCode.add(XYtoInt(x, y));
        }
        occupied += roomX * roomY;
    }
    /**
     *
     */
    private int roomLength() {
        int length = Math.floorMod(r.nextInt(), 8);
        while (length > 10 || length < 6) {
            length = Math.floorMod(r.nextInt(), 8);
        }
        return length;
    }

    private boolean valid(int x, int y , int roomX, int roomY) {
        if (x + roomX <= WIDTH && y + roomY <= HEIGHT) {
            for (int i = 0; i < roomX; i++) {
                for (int j = 0; j < roomY; j++) {
                    if (ourWorld[x + i][y + j] == Tileset.FLOOR) {
                        return false;
                    }
                }
            }
            return true;
        } else {
            return false;
        }
    }

    private void generatePaths() {

    }
    private int XYtoInt(int x, int y) {
        return x + WIDTH * y;
    }
}
