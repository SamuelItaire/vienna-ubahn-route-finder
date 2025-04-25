package com.example.ca2jamestreacysamitaire;

import java.util.*;

/**
 * This class implements a modified version of Dijkstra's algorithm that adds a penalty
 * for changing lines. This helps find routes that minimize both distance and the number
 * of line changes, which can be more convenient for travelers.
 * 
 * The algorithm works similarly to standard Dijkstra, but keeps track of the current line
 * and adds a penalty to the distance whenever a line change occurs.
 */
class DijkstraWithPenalty {
    /**
     * Finds the shortest path between two stations, with a penalty for changing lines.
     * 
     * @param graph The graph representing the U-Bahn network
     * @param start The name of the starting station
     * @param end The name of the destination station
     * @param penalty The penalty (in distance units) to add for each line change
     * @return A list of station names representing the shortest path, or an empty list if no path exists
     */
    public static List<String> findPath(Graph graph, String start, String end, double penalty) {
        /**
         * This inner class represents the state of a node (station) during the search.
         * It keeps track of:
         * - The station name
         * - The total distance so far (including penalties)
         * - The current line we're on
         * - The path taken to reach this station
         */
        class NodeState {
            String stationName;      // The name of this station
            double totalDistance;    // Total distance to reach this station (including penalties)
            String currentLine;      // The line we're currently on (null if this is the start)
            List<String> pathSoFar;  // The path taken to reach this station

            /**
             * Creates a new node state.
             * 
             * @param stationName The name of the station
             * @param totalDistance The total distance to reach this station
             * @param currentLine The line we're currently on
             * @param pathSoFar The path taken to reach this station
             */
            NodeState(String stationName, double totalDistance, String currentLine, List<String> pathSoFar) {
                this.stationName = stationName;
                this.totalDistance = totalDistance;
                this.currentLine = currentLine;
                this.pathSoFar = pathSoFar;
            }
        }

        // Priority queue to determine which station to visit next
        // Stations are ordered by their total distance (including penalties)
        PriorityQueue<NodeState> stationsToVisit = new PriorityQueue<>(
            Comparator.comparingDouble(nodeState -> nodeState.totalDistance)
        );

        // Map to keep track of the best distance found to each station
        Map<String, Double> bestDistances = new HashMap<>();

        // Start with the initial station
        stationsToVisit.add(new NodeState(
            start,                          // Start at the starting station
            0.0,                            // Initial distance is 0
            null,                           // No line yet (we're just starting)
            new ArrayList<>(List.of(start)) // Initial path contains just the start station
        ));

        // Main algorithm loop
        while (!stationsToVisit.isEmpty()) {
            // Get the station with the smallest total distance
            NodeState currentNode = stationsToVisit.poll();

            // If we've already found a better path to this station, skip it
            if (bestDistances.containsKey(currentNode.stationName) && 
                bestDistances.get(currentNode.stationName) <= currentNode.totalDistance) {
                continue;
            }

            // Record this as the best path to this station so far
            bestDistances.put(currentNode.stationName, currentNode.totalDistance);

            // If we've reached the destination, return the path
            if (currentNode.stationName.equals(end)) {
                return currentNode.pathSoFar;
            }

            // Explore all connections from this station
            for (Edge edge : graph.get(currentNode.stationName).edges) {
                // Start with the basic distance cost
                double connectionCost = edge.distance;

                // Add a penalty if we're changing lines
                if (currentNode.currentLine != null && !currentNode.currentLine.equals(edge.line)) {
                    connectionCost += penalty;
                }

                // Create the path to the next station
                List<String> newPath = new ArrayList<>(currentNode.pathSoFar);
                newPath.add(edge.target.name);

                // Add the next station to the queue
                stationsToVisit.add(new NodeState(
                    edge.target.name,                      // Next station
                    currentNode.totalDistance + connectionCost,  // Updated total distance
                    edge.line,                             // The line we're now on
                    newPath                                // Updated path
                ));
            }
        }

        // If we've explored all possible paths and haven't found the destination,
        // return an empty list to indicate that no path exists
        return List.of();
    }
}
