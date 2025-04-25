package com.example.ca2jamestreacysamitaire;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * This class represents the Vienna U-Bahn network as a graph.
 * A graph is a collection of stations (nodes) connected by edges (train lines).
 */
class Graph {
    // Store all stations in a map where the key is the station name and the value is the Station object
    // This makes it easy to look up stations by name
    Map<String, Station> stations = new HashMap<>();

    /**
     * Adds a new station to the graph.
     * If the station already exists, it won't be added again.
     * 
     * @param name The name of the station
     * @param lat The latitude coordinate of the station
     * @param lon The longitude coordinate of the station
     */
    public void addStation(String name, double lat, double lon) {
        // putIfAbsent only adds the station if it doesn't already exist in the map
        stations.putIfAbsent(name, new Station(name, lat, lon));
    }

    /**
     * Adds a connection (edge) between two stations.
     * Since the U-Bahn network is undirected (trains can go both ways),
     * we add the edge in both directions.
     * 
     * @param from The name of the first station
     * @param to The name of the second station
     * @param distance The distance between the stations
     * @param line The U-Bahn line that connects these stations (e.g., "U1", "U2")
     */
    public void addEdge(String from, String to, double distance, String line) {
        // Get the Station objects for both stations
        Station stationA = stations.get(from);
        Station stationB = stations.get(to);

        // Add edges in both directions (from A to B and from B to A)
        stationA.addEdge(new Edge(stationB, distance, line));
        stationB.addEdge(new Edge(stationA, distance, line));
    }

    /**
     * Gets a station by its name.
     * 
     * @param name The name of the station to get
     * @return The Station object, or null if no station with that name exists
     */
    public Station get(String name) {
        return stations.get(name);
    }

    /**
     * Gets all stations in the graph.
     * 
     * @return A collection of all Station objects
     */
    public Collection<Station> getAllStations() {
        return stations.values();
    }
}
