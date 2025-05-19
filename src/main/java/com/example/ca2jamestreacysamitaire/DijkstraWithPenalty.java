package com.example.ca2jamestreacysamitaire;

import java.util.*;

class DijkstraWithPenalty {
    // Finds the shortest path between two stations, penalizing line changes
    public static List<String> findPath(Graph graph, String start, String end, double penalty) {
        class NodeState {
            String stationName;
            double totalDistance;
            String currentLine;
            List<String> pathSoFar;

            NodeState(String stationName, double totalDistance, String currentLine, List<String> pathSoFar) {
                this.stationName = stationName;
                this.totalDistance = totalDistance;
                this.currentLine = currentLine;
                this.pathSoFar = pathSoFar;
            }
        }

        PriorityQueue<NodeState> stationsToVisit = new PriorityQueue<>(
                Comparator.comparingDouble(node -> node.totalDistance)
        );

        Map<String, Double> bestDistances = new HashMap<>();

        stationsToVisit.add(new NodeState(start, 0.0, null, new ArrayList<>(List.of(start))));

        while (!stationsToVisit.isEmpty()) {
            NodeState current = stationsToVisit.poll();

            if (bestDistances.containsKey(current.stationName) &&
                    bestDistances.get(current.stationName) <= current.totalDistance) {
                continue;
            }

            bestDistances.put(current.stationName, current.totalDistance);

            if (current.stationName.equals(end)) {
                return current.pathSoFar;
            }

            for (Edge edge : graph.get(current.stationName).edges) {
                double cost = edge.distance;
                if (current.currentLine != null && !current.currentLine.equals(edge.line)) {
                    cost += penalty; // Apply penalty for line change
                }

                List<String> newPath = new ArrayList<>(current.pathSoFar);
                newPath.add(edge.target.name);

                stationsToVisit.add(new NodeState(
                        edge.target.name,
                        current.totalDistance + cost,
                        edge.line,
                        newPath
                ));
            }
        }

        return List.of(); // No path found
    }
}
