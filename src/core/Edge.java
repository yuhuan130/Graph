package core;

public class Edge {
    Node room1, room2;
    double weight;

    Edge(Node room1, Node room2, double weight) {
        this.room1 = room1;
        this.room2 = room2;
        this.weight = weight;
    }
}
