package core;

import edu.princeton.cs.algs4.StdDraw;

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
}
