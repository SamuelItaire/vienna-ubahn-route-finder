package com.example.ca2jamestreacysamitaire;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Collection;

// Tests for the Graph class which represents the metro network
class GraphTest {
    private Graph graph;

    // Sets up a test graph with three stations and two connections for testing
    @BeforeEach
    void setUp() {
        graph = new Graph();
        // Add some test stations
        graph.addStation("Station1", 48.2, 16.3);
        graph.addStation("Station2", 48.3, 16.4);
        graph.addStation("Station3", 48.4, 16.5);

        // Add some test edges
        graph.addEdge("Station1", "Station2", 1.0, "U1");
        graph.addEdge("Station2", "Station3", 1.5, "U1");
    }

    // Tests adding a new station to the graph
    @Test
    void testAddStation() {
        // Add a new station
        graph.addStation("Station4", 48.5, 16.6);

        // Verify it was added
        Station station = graph.get("Station4");
        assertNotNull(station);
        assertEquals("Station4", station.name);
        assertEquals(48.5, station.lat);
        assertEquals(16.6, station.lon);
    }

    // Tests adding a new edge between stations in the graph
    // Verifies that edges are added in both directions (undirected graph)
    @Test
    void testAddEdge() {
        // Add a new edge
        graph.addEdge("Station1", "Station3", 2.0, "U2");

        // Verify it was added to both stations (since it's an undirected graph)
        Station station1 = graph.get("Station1");
        Station station3 = graph.get("Station3");

        boolean foundEdgeInStation1 = false;
        for (Edge edge : station1.edges) {
            if (edge.target.name.equals("Station3") && edge.line.equals("U2")) {
                foundEdgeInStation1 = true;
                assertEquals(2.0, edge.distance);
                break;
            }
        }
        assertTrue(foundEdgeInStation1);

        boolean foundEdgeInStation3 = false;
        for (Edge edge : station3.edges) {
            if (edge.target.name.equals("Station1") && edge.line.equals("U2")) {
                foundEdgeInStation3 = true;
                assertEquals(2.0, edge.distance);
                break;
            }
        }
        assertTrue(foundEdgeInStation3);
    }

    // Tests retrieving a station by name from the graph
    // Also tests behavior when requesting a non-existent station
    @Test
    void testGetStation() {
        Station station = graph.get("Station1");
        assertNotNull(station);
        assertEquals("Station1", station.name);
        assertEquals(48.2, station.lat);
        assertEquals(16.3, station.lon);

        // Test getting a non-existent station
        assertNull(graph.get("NonExistentStation"));
    }

    // Tests retrieving all stations from the graph
    // Verifies that all expected stations are present in the collection
    @Test
    void testGetAllStations() {
        Collection<Station> stations = graph.getAllStations();
        assertEquals(3, stations.size());

        boolean foundStation1 = false;
        boolean foundStation2 = false;
        boolean foundStation3 = false;

        for (Station station : stations) {
            if (station.name.equals("Station1")) foundStation1 = true;
            if (station.name.equals("Station2")) foundStation2 = true;
            if (station.name.equals("Station3")) foundStation3 = true;
        }

        assertTrue(foundStation1);
        assertTrue(foundStation2);
        assertTrue(foundStation3);
    }
}
