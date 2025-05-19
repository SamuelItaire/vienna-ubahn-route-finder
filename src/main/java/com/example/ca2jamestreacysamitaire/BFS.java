package com.example.ca2jamestreacysamitaire;

import java.util.*;

class BFS {
    // Finds the shortest route (fewest stations) between two stations
    public static List<String> findShortestRoute(Graph graph, String start, String end) {
        Queue<List<String>> pathQueue = new LinkedList<>();
        Set<String> visitedStations = new HashSet<>();

        pathQueue.add(List.of(start));

        while (!pathQueue.isEmpty()) {
            List<String> currentPath = pathQueue.poll();
            String currentStation = currentPath.get(currentPath.size() - 1);

            if (currentStation.equals(end)) {
                return currentPath;
            }

            if (!visitedStations.contains(currentStation)) {
                visitedStations.add(currentStation);

                for (Edge edge : graph.get(currentStation).edges) {
                    List<String> newPath = new ArrayList<>(currentPath);
                    newPath.add(edge.target.name);
                    pathQueue.add(newPath);
                }
            }
        }

        return List.of();
    }
}
