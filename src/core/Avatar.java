package core;

import tileengine.Tileset;
import java.io.*;

public class Avatar {
    World world;
    int coOrdX;
    int coOrdY;

    // Constructor for new worlds, spawn avatar at first room
    public Avatar(World world) {
        this.world = world;
        spawn();
    }

    // Constructor for loading avatar from file
    public Avatar(World world, int x, int y) {
        this.world = world;
        this.coOrdX = x;
        this.coOrdY = y;
        world.ourWorld[x][y] = Tileset.AVATAR;  // Set avatar position on the world
    }

    // Spawns avatar in the first room
    private void spawn() {
        Node place = world.rooms.getFirst();
        world.ourWorld[place.x][place.y] = Tileset.AVATAR;
        coOrdX = place.x;
        coOrdY = place.y;
    }

    // Handles movement input (WASD keys)
    public void detectMove(char c) {
        int dx = 0;
        int dy = 0;
        if (c == 'W' || c == 'w') {
            dy += 1;
        } else if (c == 'A' || c == 'a') {
            dx -= 1;
        } else if (c == 'S' || c == 's') {
            dy -= 1;
        } else if (c == 'D' || c == 'd') {
            dx += 1;
        }
        move(dx, dy);
    }

    // Moves avatar to a new position if valid
    private void move(int deltaX, int deltaY) {
        int nextX = coOrdX + deltaX;
        int nextY = coOrdY + deltaY;
        if (canMove(nextX, nextY)) {
            world.ourWorld[coOrdX][coOrdY] = Tileset.FLOOR;
            world.ourWorld[nextX][nextY] = Tileset.AVATAR;
            coOrdX = nextX;
            coOrdY = nextY;
        }
    }

    // Checks if the avatar can move to a position (not out of bounds or onto a wall)
    private boolean canMove(int nextX, int nextY) {
        if (nextX < world.WIDTH && nextX >= 0 && nextY >= 0 && nextY < world.HEIGHT) {
            return world.ourWorld[nextX][nextY] != Tileset.WALL;
        }
        return false;
    }
}