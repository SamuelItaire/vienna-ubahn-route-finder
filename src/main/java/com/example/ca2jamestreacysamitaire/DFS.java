package com.example.ca2jamestreacysamitaire;

import java.util.*;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

class DFS {
    public static List<List<String>> findAllRoutes(Graph g, String start, String end) {
        List<List<String>> result = new ArrayList<>();
        dfsHelper(g, start, end, new HashSet<>(), new ArrayList<>(), result);
        return result;
    }

    private static void dfsHelper(Graph g, String current, String end, Set<String> visited, List<String> path, List<List<String>> result) {
        visited.add(current);
        path.add(current);

        if (current.equals(end)) {
            result.add(new ArrayList<>(path));
        } else {
            for (Edge edge : g.get(current).edges) {
                if (!visited.contains(edge.target.name)) {
                    dfsHelper(g, edge.target.name, end, visited, path, result);
                }
            }
        }

        visited.remove(current);
        path.remove(path.size() - 1);
    }
}