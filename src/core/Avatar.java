package core;

import tileengine.Tileset;

public class Avatar {
    World world;
    int coOrdX;
    int coOrdY;

    public Avatar(World world) {
        this.world = world;
        spawn();
    }

    private void spawn() {
        Node place = world.rooms.getFirst();
        world.ourWorld[place.x][place.y] = Tileset.AVATAR;
        coOrdX = place.x;
        coOrdY = place.y;
    }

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

    private boolean canMove(int nextX, int nextY) {
        if (nextX < world.WIDTH && nextX > 0 && nextY > 0 && nextY < world.HEIGHT) {
            return world.ourWorld[nextX][nextY] != Tileset.WALL;
        }
        return false;
    }
 }
