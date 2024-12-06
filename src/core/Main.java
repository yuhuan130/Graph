package core;

import tileengine.TERenderer;
import tileengine.TETile;
import edu.princeton.cs.algs4.StdDraw;
import tileengine.Tileset;
import utils.FileUtils;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Random;

public class Main {

    public static final int WIDTH = 90;
    public static final int HEIGHT = 45;
    static TETile[][] world;
    static TERenderer ter = new TERenderer();
    static Random r = new Random();
    static Avatar avt = null;
    static boolean lineOfSightActive = false;
    static final String SAVE_FILE = "src/save.txt";

    // Music player instance
    static MusicPlayer musicPlayer;

    public static void main(String[] args) {
        musicPlayer = new MusicPlayer("src/resources/music/menu_music.wav");
        musicPlayer.playLoop();
        int i = 0;
        MainMenu.displayMainMenu();

        while (true) {
            if (StdDraw.hasNextKeyTyped()) {
                char input = StdDraw.nextKeyTyped();

                if ((input == 'N' || input == 'n') && i < 1) {
                    MainMenu.displayEnterSeed();
                    processSeedInput();
                    i += 1;
                } else if (input == 'L' || input == 'l') {
                    saveBoard(); // Save current game state
                } else if (input == 'Q' || input == 'q') {
                    System.exit(0);
                } else if (input == 'V' || input == 'v') {
                    lineOfSightActive = !lineOfSightActive;
                }

                if (avt != null && world != null) { // Game is in progress
                    avt.detectMove(input);
                    if (lineOfSightActive) {
                        renderWithLineOfSight();
                    } else {
                        ter.renderFrame(world);
                    }
                } else { // Main menu input handler
                    if (input == 'N' || input == 'n') {
                        resetToMainMenu();
                    } else if (input == 'L' || input == 'l') {
                        MainMenu.displayWorld();
                    } else if (input == 'Q' || input == 'q') {
                        System.exit(0);
                    }
                }
            }
        }
    }

    private static void resetToMainMenu() {
        // Clear current game state
        world = null;
        avt = null;
        lineOfSightActive = false;

        if (!musicPlayer.isPlaying()) {
            musicPlayer.playLoop();
        }

        MainMenu.displayMainMenu();
    }

    private static void processSeedInput() {
        StringBuilder seedBuilder = new StringBuilder();

        while (true) {
            if (StdDraw.hasNextKeyTyped()) {
                char input = StdDraw.nextKeyTyped();

                if (Character.isDigit(input)) {
                    seedBuilder.append(input);

                    StdDraw.clear(StdDraw.BLACK);
                    StdDraw.text(0.5, 0.8, "Enter a seed followed by S");
                    StdDraw.text(0.5, 0.6, "Seed: " + seedBuilder.toString());
                    StdDraw.show();
                } else if (input == 'S' || input == 's') {
                    long seed = Long.parseLong(seedBuilder.toString());
                    createWorldWithSeed(seed);
                    musicPlayer.stop();
                    break;
                }
            }
        }
    }

    private static void renderWithLineOfSight() {
        if (world == null) {
            System.out.println("World is not initialized!");
            return;
        }

        int avatarX = avt.coOrdX;
        int avatarY = avt.coOrdY;
        int radius = 5;

        for (int x = 0; x < WIDTH; x++) {
            for (int y = 0; y < HEIGHT; y++) {
                if (world[x][y] == null) {
                    StdDraw.setPenColor(StdDraw.BLACK);
                    StdDraw.filledSquare(x + 0.5, y + 0.5, 0.5);
                    continue;
                }

                if (isVisible(x, y, avatarX, avatarY, radius)) {
                    String filepath = world[x][y].getFilepath();
                    if (filepath != null) {
                        StdDraw.picture(x + 0.5, y + 0.5, filepath);
                    } else {
                        world[x][y].draw(x, y);
                    }
                } else {
                    StdDraw.setPenColor(StdDraw.BLACK);
                    StdDraw.filledSquare(x + 0.5, y + 0.5, 0.5);
                }
            }
        }

        StdDraw.show();
    }

    private static boolean isVisible(int x, int y, int avatarX, int avatarY, int radius) {
        int dx = x - avatarX;
        int dy = y - avatarY;
        if (Math.sqrt(dx * dx + dy * dy) > radius) {
            return false; //if it is outside the radius
        }

        int steps = Math.max(Math.abs(dx), Math.abs(dy));
        for (int i = 1; i <= steps; i++) {
            int stepX = avatarX + dx * i / steps;
            int stepY = avatarY + dy * i / steps;
            if (world[stepX][stepY].equals(Tileset.WALL)) {
                return false;
            }
        }

        return true;
    }

    private static void createWorldWithSeed(long seed) {
        ter.initialize(WIDTH, HEIGHT);
        World backEnd = new World(WIDTH, HEIGHT, (int) seed);
        world = backEnd.ourWorld;
        avt = new Avatar(backEnd);
        ter.renderFrame(world);
    }

    public static void saveBoard() {
        // Prepare the save data as a StringBuilder
        StringBuilder sb = new StringBuilder();

        // Save the width and height of the world
        sb.append(WIDTH);
        sb.append(" ");
        sb.append(HEIGHT);
        sb.append("\n");

        // Save the current avatar's position (coOrdX, coOrdY)
        sb.append(avt.coOrdX);
        sb.append(" ");
        sb.append(avt.coOrdY);
        sb.append("\n");

        // Save the world state (tile types)
        for (int j = HEIGHT - 1; j > -1; j--) {
            for (int i = 0; i < WIDTH; i++) {
                if (world[i][j] == Tileset.NOTHING) {
                    sb.append(0);
                } else if (world[i][j] == Tileset.FLOOR) {
                    sb.append(1);
                } else if (world[i][j] == Tileset.WALL) {
                    sb.append(2);
                } else if (world[i][j] == Tileset.AVATAR) {
                    sb.append(3);
                }
            }
            sb.append("\n");
        }

        // Write the save data to the save file (overwrite)
        FileUtils.writeFile(SAVE_FILE, sb.toString());
    }

    // Method to display the contents of save.txt
    private static void displaySaveFileContents() {
        try (BufferedReader reader = new BufferedReader(new FileReader(SAVE_FILE))) {
            String line;
            StdDraw.clear(StdDraw.BLACK); // Clear the screen
            int yPos = 0; // Start at the top of the screen
            StdDraw.setPenColor(StdDraw.WHITE);

            while ((line = reader.readLine()) != null) {
                StdDraw.text(0.5, 0.8 - (yPos * 0.05), line); // Adjust y position for each line
                yPos++;
            }
            StdDraw.show(); // Display the content
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}


