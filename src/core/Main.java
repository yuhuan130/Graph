package core;

import tileengine.TERenderer;
import tileengine.TETile;
import tileengine.Tileset;

import java.util.Random;

public class Main {

    private static final int WIDTH = 80;
    private static final int HEIGHT = 40;

    public static void main(String[] args) {

        TERenderer ter = new TERenderer();
        ter.initialize(WIDTH, HEIGHT);
        TETile[][] world = new World(WIDTH, HEIGHT, 9175175453107860151L).ourWorld;
        ter.renderFrame(world);
    }
}
