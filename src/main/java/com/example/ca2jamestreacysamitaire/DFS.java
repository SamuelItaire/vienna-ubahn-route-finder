package com.example.ca2jamestreacysamitaire;

import java.util.*;

/**
 * This class implements the Depth-First Search (DFS) algorithm for finding all possible routes
 * between two stations in the Vienna U-Bahn network.
 * 
 * DFS works by exploring as far as possible along each branch before backtracking.
 * This allows it to find all possible routes between two stations, not just the shortest one.
 */
class DFS {
    /**
     * Finds all possible routes between two stations.
     * 
     * @param graph The graph representing the U-Bahn network
     * @param start The name of the starting station
     * @param end The name of the destination station
     * @return A list of routes, where each route is a list of station names
     */
    public static List<List<String>> findAllRoutes(Graph graph, String start, String end) {
        // List to store all routes we find
        List<List<String>> allRoutes = new ArrayList<>();

        // Start the recursive DFS search
        dfsHelper(graph, start, end, new HashSet<>(), new ArrayList<>(), allRoutes);

        return allRoutes;
    }

    /**
     * Helper method for the DFS algorithm that recursively explores all possible routes.
     * 
     * @param graph The graph representing the U-Bahn network
     * @param currentStation The current station being explored
     * @param endStation The destination station
     * @param visitedStations Set of stations already visited in the current path (to avoid cycles)
     * @param currentPath The current path being explored
     * @param allRoutes List to store all routes found
     */
    private static void dfsHelper(Graph graph, String currentStation, String endStation, 
                                 Set<String> visitedStations, List<String> currentPath, 
                                 List<List<String>> allRoutes) {
        // Mark the current station as visited
        visitedStations.add(currentStation);

        // Add the current station to the path
        currentPath.add(currentStation);

        // If we've reached the destination
        if (currentStation.equals(endStation)) {
            // Add a copy of the current path to the list of all routes
            allRoutes.add(new ArrayList<>(currentPath));
        } else {
            // Otherwise, explore all connections from this station
            for (Edge edge : graph.get(currentStation).edges) {
                String nextStation = edge.target.name;

                // Only visit stations we haven't visited yet in this path
                if (!visitedStations.contains(nextStation)) {
                    // Recursively explore from the next station
                    dfsHelper(graph, nextStation, endStation, visitedStations, currentPath, allRoutes);
                }
            }
        }

        // Backtrack: remove the current station from the path and mark it as unvisited
        // This is crucial for DFS to explore all possible paths
        visitedStations.remove(currentStation);
        currentPath.remove(currentPath.size() - 1);
    }
}
