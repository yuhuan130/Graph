package core;

import tileengine.TERenderer;
import tileengine.TETile;
import edu.princeton.cs.algs4.StdDraw;
import tileengine.Tileset;
import java.io.*;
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
    static MusicPlayer musicPlayer;
    static World currentWorld; // Add this to keep track of the current world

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
                    loadGame();
                } else if (input == 'Q' || input == 'q' || input == ':') {
                    saveGame();
                    System.exit(0);
                } else if (input == 'V' || input == 'v') {
                    lineOfSightActive = !lineOfSightActive;
                }

                if (avt != null && world != null) {
                    avt.detectMove(input);
                    if (lineOfSightActive) {
                        renderWithLineOfSight();
                    } else {
                        ter.renderFrame(world);
                    }
                } else {
                    if (input == 'N' || input == 'n') {
                        resetToMainMenu();
                    } else if (input == 'L' || input == 'l') {
                        MainMenu.displayWorld();
                    } else if (input == 'Q' || input == 'q') {
                        saveGame();
                        System.exit(0);
                    }
                }
            }
        }
    }

    private static void resetToMainMenu() {
        world = null;
        avt = null;
        currentWorld = null; // Reset current world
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
            return false;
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
        currentWorld = new World(WIDTH, HEIGHT, seed);
        world = currentWorld.ourWorld;
        avt = new Avatar(currentWorld);
        ter.renderFrame(world);
    }

    private static void saveGame() {
        StringBuilder sb = new StringBuilder();
        sb.append(WIDTH).append(" ").append(HEIGHT).append("\n");
        sb.append(avt.coOrdX).append(" ").append(avt.coOrdY).append("\n");
        for (int y = HEIGHT - 1; y >= 0; y--) {
            for (int x = 0; x < WIDTH; x++) {
                if (world[x][y] == Tileset.NOTHING) {
                    sb.append("0 ");
                } else if (world[x][y] == Tileset.FLOOR) {
                    sb.append("1 ");
                } else if (world[x][y] == Tileset.WALL) {
                    sb.append("2 ");
                } else if (world[x][y] == Tileset.AVATAR) {
                    sb.append("3 ");
                }
            }
            sb.append("\n");
        }
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(SAVE_FILE))) {
            writer.write(sb.toString());
        } catch (IOException e) {
            System.out.println("Error saving game: " + e.getMessage());
        }
    }

    private static void loadGame() {
        try (BufferedReader reader = new BufferedReader(new FileReader(SAVE_FILE))) {
            // Read the world dimensions (width and height)
            String[] dimensions = reader.readLine().split(" ");
            int width = Integer.parseInt(dimensions[0]);
            int height = Integer.parseInt(dimensions[1]);
            world = new TETile[width][height];

            // Read avatar position (coordinates)
            String[] avatarPos = reader.readLine().split(" ");
            int avatarX = Integer.parseInt(avatarPos[0]);
            int avatarY = Integer.parseInt(avatarPos[1]);

            // Load the world state
            for (int y = height - 1; y >= 0; y--) {
                String[] row = reader.readLine().split(" ");
                for (int x = 0; x < width; x++) {
                    switch (row[x]) {
                        case "0":
                            world[x][y] = Tileset.NOTHING;
                            break;
                        case "1":
                            world[x][y] = Tileset.FLOOR;
                            break;
                        case "2":
                            world[x][y] = Tileset.WALL;
                            break;
                        case "3":
                            world[x][y] = Tileset.AVATAR;
                            break;
                    }
                }
            }

            // Reinitialize the TERenderer
            ter.initialize(WIDTH, HEIGHT);

            // Create the currentWorld instance using the loaded world array
            currentWorld = new World(WIDTH, HEIGHT, System.currentTimeMillis());
            currentWorld.ourWorld = world;

            // Reinitialize the Avatar instance
            avt = new Avatar(currentWorld, avatarX, avatarY);

            // Render the loaded world
            ter.renderFrame(world);
            musicPlayer.stop();
        } catch (IOException e) {
            System.out.println("Error loading saved game: " + e.getMessage());
        }
    }
    }
