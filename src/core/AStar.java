package core;

import tileengine.TETile;
import tileengine.Tileset;

import java.util.*;

public class AStar {
    private final int WIDTH;
    private final int HEIGHT;
    private TETile[][] world;
    private boolean enemy;

    public AStar(TETile[][] world, boolean enemy) {
        this.WIDTH = world.length;
        this.HEIGHT = world[0].length;
        this.world = world;
        this.enemy = enemy;
    }

    public List<Node> aStarPath(int startX, int startY, int goalX, int goalY) {
        Node[][] nodes = initializeNodes();
        Node startNode = nodes[startX][startY];
        Node goalNode = nodes[goalX][goalY];

        PriorityQueue<Node> openList = new PriorityQueue<>(Comparator.comparingDouble(n -> n.f));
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
                if (closedList.contains(neighbor)) {
                    continue;
                }
                double tentativeG = current.g + 1; // Assume cost of moving to a neighbor is 1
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
        return null; // No path found
    }

    private Node[][] initializeNodes() {
        Node[][] nodes = new Node[WIDTH][HEIGHT];
        for (int x = 0; x < WIDTH; x++) {
            for (int y = 0; y < HEIGHT; y++) {
                nodes[x][y] = new Node(x, y);
            }
        }
        return nodes;
    }

    private List<Node> getNeighbors(Node[][] nodes, Node node) {
        List<Node> neighbors = new ArrayList<>();
        int[][] directions = {{0, 1}, {1, 0}, {0, -1}, {-1, 0}}; // Up, right, down, left

        for (int[] dir : directions) {
            int newX = node.x + dir[0];
            int newY = node.y + dir[1];
            if (enemy && enemyIsWalkable(newX, newY)) {
                neighbors.add(nodes[newX][newY]);
            } else if (!enemy && isWalkable(newX, newY)) {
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
    private double heuristic(Node a, Node b) {
        return Math.abs(a.x - b.x) + Math.abs(a.y - b.y);
    }
    private boolean isWalkable(int x, int y) {
        return (x != 0 && y != 0 && y != HEIGHT - 1 && x != WIDTH - 1);
    }
    private boolean enemyIsWalkable(int x, int y) {
        return (world[x][y] == Tileset.FLOOR || world[x][y] == Tileset.AVATAR || world[x][y] == Tileset.UNLOCKED_DOOR);
//        x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT &&
    }
}

