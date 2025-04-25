package com.example.ca2jamestreacysamitaire;

import java.util.*;

class DijkstraWithPenalty {
    public static List<String> findPath(Graph g, String start, String end, double penalty) {
        class NodeState {
            String station;
            double dist;
            String line;
            List<String> path;

            NodeState(String station, double dist, String line, List<String> path) {
                this.station = station;
                this.dist = dist;
                this.line = line;
                this.path = path;
            }
        }

        PriorityQueue<NodeState> pq = new PriorityQueue<>(Comparator.comparingDouble(ns -> ns.dist));
        Map<String, Double> visited = new HashMap<>();
        pq.add(new NodeState(start, 0.0, null, new ArrayList<>(List.of(start))));

        while (!pq.isEmpty()) {
            NodeState current = pq.poll();

            if (visited.containsKey(current.station) && visited.get(current.station) <= current.dist) continue;
            visited.put(current.station, current.dist);

            if (current.station.equals(end)) {
                return current.path;
            }

            for (Edge edge : g.get(current.station).edges) {
                double cost = edge.distance;
                if (current.line != null && !current.line.equals(edge.line)) {
                    cost += penalty;
                }
                List<String> newPath = new ArrayList<>(current.path);
                newPath.add(edge.target.name);
                pq.add(new NodeState(edge.target.name, current.dist + cost, edge.line, newPath));
            }
        }

        return List.of();
    }
}
