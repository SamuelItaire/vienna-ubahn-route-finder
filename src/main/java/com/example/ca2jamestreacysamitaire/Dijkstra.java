package com.example.ca2jamestreacysamitaire;

import java.util.*;

/**
 * This class implements Dijkstra's algorithm for finding the shortest path
 * between two stations in terms of distance.
 * 
 * Dijkstra's algorithm works by maintaining a priority queue of stations to visit,
 * ordered by their current shortest known distance from the start station.
 * It guarantees finding the shortest path in terms of total distance.
 */
class Dijkstra {
    /**
     * Finds the shortest path (in terms of distance) between two stations.
     * 
     * @param graph The graph representing the U-Bahn network
     * @param start The name of the starting station
     * @param end The name of the destination station
     * @return A list of station names representing the shortest path, or an empty list if no path exists
     */
    public static List<String> findShortestPath(Graph graph, String start, String end) {
        // Map to store the shortest known distance to each station
        Map<String, Double> distances = new HashMap<>();

        // Map to store the previous station in the shortest path to each station
        Map<String, String> previousStations = new HashMap<>();

        // Priority queue to determine which station to visit next
        // Stations are ordered by their current shortest known distance from the start
        PriorityQueue<String> stationsToVisit = new PriorityQueue<>(
            Comparator.comparingDouble(station -> distances.get(station))
        );

        // Initialize distances: set all stations to infinity except the start station
        for (String stationName : graph.stations.keySet()) {
            distances.put(stationName, Double.MAX_VALUE);
        }
        distances.put(start, 0.0);  // Distance to start station is 0

        // Add the start station to the priority queue
        stationsToVisit.add(start);

        // Main Dijkstra algorithm loop
        while (!stationsToVisit.isEmpty()) {
            // Get the station with the smallest distance
            String currentStation = stationsToVisit.poll();

            // If we've reached the destination, we can stop
            if (currentStation.equals(end)) break;

            // Check all neighboring stations
            for (Edge edge : graph.get(currentStation).edges) {
                String neighborStation = edge.target.name;

                // Calculate potential new distance to this neighbor
                double newDistance = distances.get(currentStation) + edge.distance;

                // If we found a shorter path to the neighbor
                if (newDistance < distances.get(neighborStation)) {
                    // Update the distance
                    distances.put(neighborStation, newDistance);

                    // Update the previous station
                    previousStations.put(neighborStation, currentStation);

                    // Add the neighbor to the priority queue to visit later
                    stationsToVisit.add(neighborStation);
                }
            }
        }

        // Reconstruct the path from end to start using the previousStations map
        LinkedList<String> path = new LinkedList<>();
        for (String station = end; station != null; station = previousStations.get(station)) {
            path.addFirst(station);  // Add to the front to get the correct order
        }

        return path;
    }
}
