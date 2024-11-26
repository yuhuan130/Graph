package core;

import tileengine.TETile;
import tileengine.Tileset;

import java.util.*;

public class World {
    TETile[][] ourWorld;
    ArrayList<Node> rooms;
    Random r;
    int WIDTH;
    int HEIGHT;
    int total;
    int occupied;

    public World(int width, int height, long seed) {
        WIDTH = width;
        HEIGHT = height;
        ourWorld = new TETile[WIDTH][HEIGHT];
        r = new Random(seed);
        rooms = new ArrayList<>();
        occupied = 0;
        total = WIDTH * HEIGHT;
        fillEmpty();
        generateRooms();
        generatePath(Edge.createPathways(rooms));
    }

    private void fillEmpty() {
        for (int x = 0; x < ourWorld.length; x++) {
            for (int y = 0; y < ourWorld[0].length; y++) {
                ourWorld[x][y] = Tileset.NOTHING;
            }
        }
    }

    private void generateRooms() {
        while (occupied < total / 2) {
            generateOneRoom();
        }
    }

    private void generateOneRoom() {
        int x = r.nextInt(WIDTH);
        int y = r.nextInt(HEIGHT);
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
            rooms.add(new Node(x + 1, y + 1));
            occupied += roomX * roomY;
        }
    }

    private void generatePath(List<Edge> edges) {
        AStar aStar = new AStar(ourWorld, false); // Create an instance of AStar with the current world
        for (Edge edge : edges) {
            List<Node> path = aStar.aStarPath(rooms.get(edge.room1).x, rooms.get(edge.room1).y, rooms.get(edge.room2).x, rooms.get(edge.room2).y);
                for (Node node : path) {
                    if (ourWorld[node.x][node.y] != Tileset.FLOOR) {
                        ourWorld[node.x][node.y] = Tileset.FLOOR;
                        if (ourWorld[node.x + 1][node.y] != Tileset.FLOOR) {
                            ourWorld[node.x + 1][node.y] = Tileset.WALL;
                        }
                        if (ourWorld[node.x - 1][node.y] != Tileset.FLOOR) {
                            ourWorld[node.x - 1][node.y] = Tileset.WALL;
                        }
                        if (ourWorld[node.x][node.y + 1] != Tileset.FLOOR) {
                            ourWorld[node.x][node.y + 1] = Tileset.WALL;
                        }
                        if (ourWorld[node.x][node.y - 1] != Tileset.FLOOR) {
                            ourWorld[node.x][node.y - 1] = Tileset.WALL;
                        }
                }
            }
        }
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
    private int roomLength() {
        return r.nextInt(5) + 6;
    }
}

