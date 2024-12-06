package core;

import tileengine.TERenderer;
import tileengine.TETile;
import edu.princeton.cs.algs4.StdDraw;
import tileengine.Tileset;
import utils.FileUtils;

import java.util.Random;

public class Main {

    public static final int WIDTH = 90;
    public static final int HEIGHT = 45;
    static TETile[][] world;
    static TERenderer ter = new TERenderer();
    static Random r = new Random();
    static Avatar avt = null;
    //    static Enemy enm = null;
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
                    loadFile();
                } else if (input == 'Q' || input == 'q') {
                    System.exit(0);
                } else if (input == 'V' || input == 'v') {
                    lineOfSightActive = !lineOfSightActive;
                }

                if (avt != null && world != null) { // Game is in progress
                    avt.detectMove(input);
                    // enm.chase();
                    if (lineOfSightActive) {
                        renderWithLineOfSight();
                    } else {
                        ter.renderFrame(world);
                    }
                } else { // main menu input handler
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
        // enm = null;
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
                }

                else if (input == 'S' || input == 's') {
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
        // enm = new Enemy(backEnd, avt);
        ter.renderFrame(world);
    }

    private static String saveFile() {
        return null;
    }

    /**
     * Nothing: 0
     * Floor: 1
     * Wall: 2
     * Avatar: 3
     */
    public static void saveBoard() {
        StringBuilder sb = new StringBuilder();
        sb.append(WIDTH);
        sb.append(" ");
        sb.append(HEIGHT);
        sb.append("\n");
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
        FileUtils.writeFile(SAVE_FILE, sb.toString());
    }

    private static void loadFile() {
        // Read the saved file
        if (!FileUtils.fileExists(SAVE_FILE)) {
            throw new RuntimeException("Save file does not exist!");
        }
        String savedData = FileUtils.readFile(SAVE_FILE);

        // Split the contents into lines
        String[] lines = savedData.split("\n");

        // First line contains the WIDTH and HEIGHT
        String[] dimensions = lines[0].split(" ");
        int width = Integer.parseInt(dimensions[0]);
        int height = Integer.parseInt(dimensions[1]);

        // Check if dimensions match
        if (width != WIDTH || height != HEIGHT) {
            throw new RuntimeException("Loaded dimensions do not match the current world dimensions!");
        }

        // Initialize the world based on saved data
        world = new TETile[WIDTH][HEIGHT];
        for (int j = HEIGHT - 1, lineIndex = 1; j >= 0; j--, lineIndex++) {
            String line = lines[lineIndex];
            for (int i = 0; i < WIDTH; i++) {
                char tileCode = line.charAt(i);
                if (tileCode == '0') {
                    world[i][j] = Tileset.NOTHING;
                } else if (tileCode == '1') {
                    world[i][j] = Tileset.FLOOR;
                } else if (tileCode == '2') {
                    world[i][j] = Tileset.WALL;
                } else if (tileCode == '3') {
                    world[i][j] = Tileset.AVATAR;
                } else {
                    throw new RuntimeException("Unexpected tile code: " + tileCode);
                }
            }
        }
    }

    /*public static void createWorld() {
        ter.initialize(WIDTH, HEIGHT);
        World backEnd = new World(WIDTH, HEIGHT, r.nextInt());
        world = backEnd.ourWorld;
        avt = new Avatar(backEnd);
        // enm = new Enemy(backEnd, avt);
        ter.renderFrame(world);
    }*/
}
