package com.example.ca2jamestreacysamitaire;

import java.util.*;

/**
 * This class implements the Breadth-First Search (BFS) algorithm for finding the shortest route
 * between two stations in terms of the number of stations (fewest stops).
 * 
 * BFS works by exploring all stations at the current "level" before moving to stations
 * at the next level. This guarantees that the first path found to the destination
 * will have the fewest number of stations.
 */
class BFS {
    /**
     * Finds the shortest route (fewest stations) between two stations.
     * 
     * @param graph The graph representing the U-Bahn network
     * @param start The name of the starting station
     * @param end The name of the destination station
     * @return A list of station names representing the shortest route, or an empty list if no route exists
     */
    public static List<String> findShortestRoute(Graph graph, String start, String end) {
        // Queue to store paths we need to explore
        // Each path is a list of station names
        Queue<List<String>> pathQueue = new LinkedList<>();

        // Set to keep track of stations we've already visited
        // This prevents us from going in circles
        Set<String> visitedStations = new HashSet<>();

        // Start with a path containing just the starting station
        pathQueue.add(List.of(start));

        // Continue until we've explored all possible paths or found the destination
        while (!pathQueue.isEmpty()) {
            // Get the next path to explore
            List<String> currentPath = pathQueue.poll();

            // The last station in the current path
            String currentStation = currentPath.get(currentPath.size() - 1);

            // If we've reached the destination, return the path
            if (currentStation.equals(end)) {
                return currentPath;
            }

            // If we haven't visited this station before
            if (!visitedStations.contains(currentStation)) {
                // Mark it as visited
                visitedStations.add(currentStation);

                // Explore all connections from this station
                for (Edge edge : graph.get(currentStation).edges) {
                    // Create a new path by adding the next station to the current path
                    List<String> newPath = new ArrayList<>(currentPath);
                    newPath.add(edge.target.name);

                    // Add the new path to the queue for exploration
                    pathQueue.add(newPath);
                }
            }
        }

        // If we've explored all possible paths and haven't found the destination,
        // return an empty list to indicate that no route exists
        return List.of();
    }
}
