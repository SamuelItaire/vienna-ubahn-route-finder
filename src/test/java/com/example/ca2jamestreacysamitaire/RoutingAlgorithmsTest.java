package com.example.ca2jamestreacysamitaire;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.*;

class RoutingAlgorithmsTest {
    private Graph graph;

    @BeforeEach
    void setUp() {
        graph = new Graph();

        graph.addStation("A", 48.1, 16.1);
        graph.addStation("B", 48.2, 16.2);
        graph.addStation("C", 48.3, 16.3);
        graph.addStation("D", 48.2, 16.1);
        graph.addStation("E", 48.2, 16.3);
        graph.addStation("F", 48.3, 16.2);

        graph.addEdge("A", "B", 1.0, "U1");
        graph.addEdge("B", "C", 1.0, "U1");

        graph.addEdge("D", "B", 1.0, "U2");
        graph.addEdge("B", "E", 1.0, "U2");

        graph.addEdge("F", "C", 1.0, "U3");
        graph.addEdge("C", "E", 1.0, "U3");
    }

    @Test
    void testBFS() {
        List<String> path = BFS.findShortestRoute(graph, "A", "E");

        assertEquals(3, path.size());
        assertEquals("A", path.get(0));
        assertEquals("B", path.get(1));
        assertEquals("E", path.get(2));
    }

    @Test
    void testDFS() {
        List<List<String>> paths = DFS.findAllRoutes(graph, "A", "E");

        assertTrue(paths.size() > 0);

        boolean foundPath1 = false;
        boolean foundPath2 = false;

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

    @Test
    void testDijkstra() {
        List<String> path = Dijkstra.findShortestPath(graph, "A", "E");

        assertEquals(3, path.size());
        assertEquals("A", path.get(0));
        assertEquals("B", path.get(1));
        assertEquals("E", path.get(2));
    }

    @Test
    void testDijkstraWithPenalty() {
        List<String> path1 = DijkstraWithPenalty.findPath(graph, "A", "E", 0.0);
        assertEquals(3, path1.size());
        assertEquals("A", path1.get(0));
        assertEquals("B", path1.get(1));
        assertEquals("E", path1.get(2));

        List<String> path2 = DijkstraWithPenalty.findPath(graph, "A", "E", 10.0);
        assertEquals(3, path2.size());
        assertEquals("A", path2.get(0));
        assertEquals("B", path2.get(1));
        assertEquals("E", path2.get(2));
    }

    @Test
    void testStationsToAvoid() {
        List<String> path = findBFSPathWithAvoid("A", "E", Set.of("B"));

        if (!path.isEmpty()) {
            assertNotEquals("B", path.get(1));
        }
    }

    @Test
    void testWaypoints() {
        List<String> path = findPathWithWaypoints("A", "E", List.of("C"));

        assertEquals(4, path.size());
        assertEquals("A", path.get(0));
        assertEquals("B", path.get(1));
        assertEquals("C", path.get(2));
        assertEquals("E", path.get(3));
    }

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

    private List<String> findPathWithWaypoints(String start, String end, List<String> waypoints) {
        List<String> route = new ArrayList<>();
        route.add(start);

        String current = start;
        for (String waypoint : waypoints) {
            List<String> segment = BFS.findShortestRoute(graph, current, waypoint);
            if (segment.size() <= 1) {
                return List.of();
            }
            route.addAll(segment.subList(1, segment.size()));
            current = waypoint;
        }

        List<String> finalSegment = BFS.findShortestRoute(graph, current, end);
        if (finalSegment.size() <= 1) {
            return List.of();
        }
        route.addAll(finalSegment.subList(1, finalSegment.size()));

        return route;
    }
}
