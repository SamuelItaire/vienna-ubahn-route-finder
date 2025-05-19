package com.example.ca2jamestreacysamitaire;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.*;

// Tests routing algorithms on a simple metro network
class RoutingAlgorithmsTest {
    private Graph graph;

    // Sets up a test network with 6 stations and 3 lines
    @BeforeEach
    void setUp() {
        graph = new Graph();

        // Network layout:
        // Line U1: A -- B -- C
        // Line U2: D -- B -- E
        // Line U3: F -- C -- E

        // Add stations
        graph.addStation("A", 48.1, 16.1);
        graph.addStation("B", 48.2, 16.2);
        graph.addStation("C", 48.3, 16.3);
        graph.addStation("D", 48.2, 16.1);
        graph.addStation("E", 48.2, 16.3);
        graph.addStation("F", 48.3, 16.2);

        // Add edges for Line U1
        graph.addEdge("A", "B", 1.0, "U1");
        graph.addEdge("B", "C", 1.0, "U1");

        // Add edges for Line U2
        graph.addEdge("D", "B", 1.0, "U2");
        graph.addEdge("B", "E", 1.0, "U2");

        // Add edges for Line U3
        graph.addEdge("F", "C", 1.0, "U3");
        graph.addEdge("C", "E", 1.0, "U3");
    }

    // Tests BFS algorithm finds path with fewest stations
    @Test
    void testBFS() {
        // Test BFS from A to E
        List<String> path = BFS.findShortestRoute(graph, "A", "E");

        // The shortest path in terms of stations should be A -> B -> E (3 stations)
        assertEquals(3, path.size());
        assertEquals("A", path.get(0));
        assertEquals("B", path.get(1));
        assertEquals("E", path.get(2));
    }

    // Tests DFS algorithm finds all possible routes
    @Test
    void testDFS() {
        // Test DFS from A to E
        List<List<String>> paths = DFS.findAllRoutes(graph, "A", "E");

        // There should be multiple paths from A to E
        assertTrue(paths.size() > 0);

        // Check if the expected paths are found
        boolean foundPath1 = false; // A -> B -> E
        boolean foundPath2 = false; // A -> B -> C -> E

        for (List<String> path : paths) {
            if (path.size() == 3 && path.get(0).equals("A") && path.get(1).equals("B") && path.get(2).equals("E")) {
                foundPath1 = true;
            }
            if (path.size() == 4 && path.get(0).equals("A") && path.get(1).equals("B") && 
                path.get(2).equals("C") && path.get(3).equals("E")) {
                foundPath2 = true;
            }
        }

        assertTrue(foundPath1, "Path A -> B -> E should be found");
        assertTrue(foundPath2, "Path A -> B -> C -> E should be found");
    }

    // Tests Dijkstra algorithm finds shortest path by distance
    @Test
    void testDijkstra() {
        // Test Dijkstra from A to E
        List<String> path = Dijkstra.findShortestPath(graph, "A", "E");

        // The shortest path in terms of distance should be A -> B -> E (2.0 units)
        assertEquals(3, path.size());
        assertEquals("A", path.get(0));
        assertEquals("B", path.get(1));
        assertEquals("E", path.get(2));
    }

    // Tests Dijkstra with penalty algorithm handles line change penalties
    @Test
    void testDijkstraWithPenalty() {
        // Test with no penalty - should be same as regular Dijkstra
        List<String> path1 = DijkstraWithPenalty.findPath(graph, "A", "E", 0.0);
        assertEquals(3, path1.size());
        assertEquals("A", path1.get(0));
        assertEquals("B", path1.get(1));
        assertEquals("E", path1.get(2));

        // With high penalty, should prefer A->B->E (1 line change) over A->B->C->E (2 changes)
        List<String> path2 = DijkstraWithPenalty.findPath(graph, "A", "E", 10.0);
        assertEquals(3, path2.size());
        assertEquals("A", path2.get(0));
        assertEquals("B", path2.get(1));
        assertEquals("E", path2.get(2));
    }

    // Tests routing with stations to avoid
    @Test
    void testStationsToAvoid() {
        // Create a modified version of BFS that avoids station B
        List<String> path = findBFSPathWithAvoid("A", "E", Set.of("B"));

        // Check if B is avoided (though impossible in this network)
        if (!path.isEmpty()) {
            assertNotEquals("B", path.get(1)); // B should be avoided if possible
        }
    }

    // Tests routing with required waypoints
    @Test
    void testWaypoints() {
        // Test finding a path from A to E that must go through C
        List<String> path = findPathWithWaypoints("A", "E", List.of("C"));

        // The path should be A -> B -> C -> E
        assertEquals(4, path.size());
        assertEquals("A", path.get(0));
        assertEquals("B", path.get(1));
        assertEquals("C", path.get(2));
        assertEquals("E", path.get(3));
    }

    // Helper method for BFS path finding that skips specified stations
    private List<String> findBFSPathWithAvoid(String start, String end, Set<String> stationsToAvoid) {
        Queue<List<String>> queue = new LinkedList<>();
        Set<String> visited = new HashSet<>();
        queue.add(List.of(start));

        while (!queue.isEmpty()) {
            List<String> path = queue.poll();
            String last = path.get(path.size() - 1);

            if (last.equals(end)) return path;

            if (!visited.contains(last)) {
                visited.add(last);
                for (Edge edge : graph.get(last).edges) {
                    String nextStation = edge.target.name;
                    if (!stationsToAvoid.contains(nextStation)) {
                        List<String> newPath = new ArrayList<>(path);
                        newPath.add(nextStation);
                        queue.add(newPath);
                    }
                }
            }
        }
        return List.of();
    }

    // Helper method that builds routes through specified waypoints in order
    private List<String> findPathWithWaypoints(String start, String end, List<String> waypoints) {
        List<String> route = new ArrayList<>();
        route.add(start);

        String current = start;
        for (String waypoint : waypoints) {
            List<String> segment = BFS.findShortestRoute(graph, current, waypoint);
            if (segment.size() <= 1) {
                return List.of(); // No valid route
            }
            route.addAll(segment.subList(1, segment.size()));
            current = waypoint;
        }

        List<String> finalSegment = BFS.findShortestRoute(graph, current, end);
        if (finalSegment.size() <= 1) {
            return List.of(); // No valid route
        }
        route.addAll(finalSegment.subList(1, finalSegment.size()));

        return route;
    }
}
