package com.example.ca2jamestreacysamitaire;

import java.util.*;

class Dijkstra {
    public static List<String> findShortestPath(Graph graph, String start, String end) {
        Map<String, Double> distances = new HashMap<>();
        Map<String, String> previousStations = new HashMap<>();

        PriorityQueue<String> stationsToVisit = new PriorityQueue<>(
                Comparator.comparingDouble(distances::get)
        );

        for (String stationName : graph.stations.keySet()) {
            distances.put(stationName, Double.MAX_VALUE);
        }
        distances.put(start, 0.0);
        stationsToVisit.add(start);

        while (!stationsToVisit.isEmpty()) {
            String currentStation = stationsToVisit.poll();

            if (currentStation.equals(end)) break;

            for (Edge edge : graph.get(currentStation).edges) {
                String neighbor = edge.target.name;
                double newDistance = distances.get(currentStation) + edge.distance;

                if (newDistance < distances.get(neighbor)) {
                    distances.put(neighbor, newDistance);
                    previousStations.put(neighbor, currentStation);
                    stationsToVisit.add(neighbor);
                }
            }
        }

        LinkedList<String> path = new LinkedList<>();
        for (String station = end; station != null; station = previousStations.get(station)) {
            path.addFirst(station);
        }

        return path;
    }
}
