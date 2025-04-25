package com.example.ca2jamestreacysamitaire;

import java.util.*;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

class BFS {
    public static List<String> findShortestRoute(Graph g, String start, String end) {
        Queue<List<String>> queue = new LinkedList<>();
        Set<String> visited = new HashSet<>();
        queue.add(List.of(start));

        while (!queue.isEmpty()) {
            List<String> path = queue.poll();
            String last = path.get(path.size() - 1);

            if (last.equals(end)) return path;

            if (!visited.contains(last)) {
                visited.add(last);
                for (Edge edge : g.get(last).edges) {
                    List<String> newPath = new ArrayList<>(path);
                    newPath.add(edge.target.name);
                    queue.add(newPath);
                }
            }
        }
        return List.of();
    }
}