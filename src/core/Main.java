package core;

import tileengine.TERenderer;
import tileengine.TETile;
import tileengine.Tileset;

import java.util.Random;

public class Main {

    private static final int WIDTH = 90;
    private static final int HEIGHT = 45;

    public static void main(String[] args) {
        TERenderer ter = new TERenderer();
        ter.initialize(WIDTH, HEIGHT);
        TETile[][] world = new World(WIDTH, HEIGHT, new Random().nextInt()).ourWorld;
        ter.renderFrame(world);
    }
}
