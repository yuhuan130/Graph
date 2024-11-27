package core;

import edu.princeton.cs.algs4.StdDraw;
import tileengine.TERenderer;
import tileengine.TETile;

import java.util.Random;

public class MainMenu {

    public static void displayMainMenu() {
        // Set up the canvas
        StdDraw.setCanvasSize(800, 800);
        StdDraw.clear(StdDraw.BLACK); // Black background
        StdDraw.setPenColor(StdDraw.WHITE); // White text

        // Draw the menu
        StdDraw.setFont(StdDraw.getFont().deriveFont(30f)); // Title font size
        StdDraw.text(0.5, 0.8, "CS 61B: World"); // Title at the top
        StdDraw.setFont(StdDraw.getFont().deriveFont(20f)); // Options font size
        StdDraw.text(0.5, 0.6, "(N/n): New Game");
        StdDraw.text(0.5, 0.5, "(L/l): Load Game");
        StdDraw.text(0.5, 0.4, "(Q/q): Quit");

        // Show the rendered frame
        StdDraw.show();
    }

    public static void displayEnterSeed() {
        StdDraw.clear(StdDraw.BLACK);
        StdDraw.setFont(StdDraw.getFont().deriveFont(30f));
        StdDraw.text(0.5, 0.8, "Enter seed followed by S");
    }

    public static void displayWorld() {
        Random r = new Random();
        TERenderer ter = new TERenderer();
        ter.initialize(Main.WIDTH, Main.HEIGHT);
        TETile[][] world = new World(Main.WIDTH, Main.HEIGHT, r.nextInt()).ourWorld;
        ter.renderFrame(world);
    }
}
