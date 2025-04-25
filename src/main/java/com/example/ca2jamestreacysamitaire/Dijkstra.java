package com.example.ca2jamestreacysamitaire;

import java.util.*;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

class Dijkstra {
    public static List<String> findShortestPath(Graph g, String start, String end) {
        Map<String, Double> dist = new HashMap<>();
        Map<String, String> prev = new HashMap<>();
        PriorityQueue<String> pq = new PriorityQueue<>(Comparator.comparingDouble(dist::get));

        for (String s : g.stations.keySet()) dist.put(s, Double.MAX_VALUE);
        dist.put(start, 0.0);
        pq.add(start);

        while (!pq.isEmpty()) {
            String curr = pq.poll();
            if (curr.equals(end)) break;

            for (Edge e : g.get(curr).edges) {
                double alt = dist.get(curr) + e.distance;
                if (alt < dist.get(e.target.name)) {
                    dist.put(e.target.name, alt);
                    prev.put(e.target.name, curr);
                    pq.add(e.target.name);
                }
            }
        }

        LinkedList<String> path = new LinkedList<>();
        for (String at = end; at != null; at = prev.get(at)) path.addFirst(at);
        return path;
    }
}
