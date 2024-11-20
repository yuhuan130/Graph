package core;

import edu.princeton.cs.algs4.WeightedQuickUnionUF;
import tileengine.TETile;
import tileengine.Tileset;

import java.util.*;

public class World {
    TETile[][] ourWorld;
    Random r;
    int WIDTH;
    int HEIGHT;
    int total;
    int occupied;
    Queue<Node> vertices;

    public World(int width, int height, long seed) {
        WIDTH = width;
        HEIGHT = height;
        ourWorld = new TETile[WIDTH][HEIGHT];
        r = new Random(seed);
        vertices = new PriorityQueue<>();
        occupied = 0;
        total = WIDTH * HEIGHT;
        fillEmpty();
        generateRooms();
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
        while (occupied < total / 2) {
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
            Node curr = new Node(x + 1, y + 1);
            generatePath(curr);
            vertices.add(curr);
        }
        occupied += (roomX - 2) * (roomY - 2);
    }
    /**
     *
     */
    private int roomLength() {
        int length = Math.floorMod(r.nextInt(), 10);
        while (length > 10 || length < 6) {
            length = Math.floorMod(r.nextInt(), 10);
        }
        return length;
    }


    private void generatePath(Node curr) {
        if (!vertices.isEmpty()) {
            Node prev = vertices.poll();
            List<Node> path = aStarPath(prev.x, prev.y, curr.x, curr.y);
            if (path != null) {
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
            } else {
                System.out.println("No path found between (" + prev.x + ", " + prev.y + ") and (" + curr.x + ", " + curr.y + ")");
            }
        }
    }

    public List<Node> aStarPath(int startX, int startY, int goalX, int goalY) {
        Node[][] nodes = new Node[WIDTH][HEIGHT];
        for (int x = 0; x < WIDTH; x++) {
            for (int y = 0; y < HEIGHT; y++) {
                nodes[x][y] = new Node(x, y);
            }
        }
        Node startNode = nodes[startX][startY];
        Node goalNode = nodes[goalX][goalY];
        PriorityQueue<Node> openList = new PriorityQueue<>();
        Set<Node> closedList = new HashSet<>();

        startNode.g = 0;
        startNode.h = heuristic(startNode, goalNode);
        startNode.f = startNode.g + startNode.h;
        openList.add(startNode);

        while (!openList.isEmpty()) {
            Node current = openList.poll();
            if (current.x == goalX && current.y == goalY) {
                return reconstructPath(current);
            }
            closedList.add(current);
            for (Node neighbor : getNeighbors(nodes, current)) {
                if (closedList.contains(neighbor) || !isWalkable(neighbor.x, neighbor.y)) {
                    continue;
                }
                double tentativeG = current.g + 1; // Assuming uniform cost
                if (tentativeG < neighbor.g) {
                    neighbor.parent = current;
                    neighbor.g = tentativeG;
                    neighbor.h = heuristic(neighbor, goalNode);
                    neighbor.f = neighbor.g + neighbor.h;
                    if (!openList.contains(neighbor)) {
                        openList.add(neighbor);
                    }
                }
            }
        }
        return null;
    }
    private List<Node> getNeighbors(Node[][] nodes, Node node) {
        List<Node> neighbors = new ArrayList<>();
        int[][] directions = {{0, 1}, {1, 0}, {0, -1}, {-1, 0}}; // Up, right, down, left

        for (int[] dir : directions) {
            int newX = node.x + dir[0];
            int newY = node.y + dir[1];
            if (newX >= 0 && newX < WIDTH && newY >= 0 && newY < HEIGHT) {
                neighbors.add(nodes[newX][newY]);
            }
        }
        return neighbors;
    }

    private List<Node> reconstructPath(Node current) {
        List<Node> path = new ArrayList<>();
        while (current != null) {
            path.add(current);
            current = current.parent;
        }
        Collections.reverse(path);
        return path;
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
    private double heuristic(Node a, Node b) {
        return Math.abs(a.x - b.x) + Math.abs(a.y - b.y);
    }
    private boolean isWalkable(int x, int y) {
        return (x != 0 && y != 0 && y != HEIGHT && x != WIDTH);
    }
}