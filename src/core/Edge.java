package core;

import edu.princeton.cs.algs4.WeightedQuickUnionUF;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.PriorityQueue;

public class Edge {
    int room1;
    int room2;
    double weight;

    Edge(int room1, int room2, double weight) {
        this.room1 = room1;
        this.room2 = room2;
        this.weight = weight;
    }

    static ArrayList<Edge> createPathways(ArrayList<Node> rooms) {
        ArrayList<Edge> edges = new ArrayList<>();
        for (int i = 0; i < rooms.size(); i++) {
            PriorityQueue<Edge> nearest = new PriorityQueue<>(Comparator.comparingDouble(e -> e.weight));
            for (int j = 0; j < rooms.size(); j++) {
                if (i != j) {
                    double distance = rooms.get(i).distanceTo(rooms.get(j));
                    nearest.add(new Edge(i, j, distance));
                }
            }
            for (int k = 0; k < 5 && !nearest.isEmpty(); k++) {
                edges.add(nearest.poll());
            }
        }
        return kruskal(edges, rooms.size());
    }

    private static ArrayList<Edge> kruskal(ArrayList<Edge> edges, int numRooms) {
        Collections.sort(edges, Comparator.comparingDouble(e -> e.weight));
        WeightedQuickUnionUF roomKeys = new WeightedQuickUnionUF(numRooms);
        ArrayList<Edge> pathways = new ArrayList<>();
        for (Edge edge : edges) {
            if (!roomKeys.connected(edge.room1, edge.room2)) {
                pathways.add(edge);
                roomKeys.union(edge.room1, edge.room2);
            }
            if (pathways.size() == numRooms - 1) {
                break;
            }
        }
        return pathways;
    }

}
