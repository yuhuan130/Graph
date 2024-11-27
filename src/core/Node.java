package core;

class Node {
    int x, y;
    double g, h, f;
    Node parent;

    public Node(int x, int y) {
        this.x = x;
        this.y = y;
        this.g = Double.POSITIVE_INFINITY;
        this.h = 0;
        this.f = Double.POSITIVE_INFINITY;
        this.parent = null;
    }

    double distanceTo(Node other) {
        return Math.sqrt(Math.pow(this.x - other.x, 2) + Math.pow(this.y - other.y, 2));
    }
}