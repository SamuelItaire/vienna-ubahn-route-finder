package com.example.ca2jamestreacysamitaire;

import java.util.*;

class DFS {
    // Finds all possible routes between two stations
    public static List<List<String>> findAllRoutes(Graph graph, String start, String end) {
        List<List<String>> allRoutes = new ArrayList<>();
        dfsHelper(graph, start, end, new HashSet<>(), new ArrayList<>(), allRoutes);
        return allRoutes;
    }

    private static void dfsHelper(Graph graph, String currentStation, String endStation,
                                  Set<String> visitedStations, List<String> currentPath,
                                  List<List<String>> allRoutes) {
        visitedStations.add(currentStation);
        currentPath.add(currentStation);

        if (currentStation.equals(endStation)) {
            allRoutes.add(new ArrayList<>(currentPath));
        } else {
            for (Edge edge : graph.get(currentStation).edges) {
                String nextStation = edge.target.name;
                if (!visitedStations.contains(nextStation)) {
                    dfsHelper(graph, nextStation, endStation, visitedStations, currentPath, allRoutes);
                }
            }
        }

        // Backtrack to explore new paths
        visitedStations.remove(currentStation);
        currentPath.remove(currentPath.size() - 1);
    }
}
