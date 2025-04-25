package com.example.ca2jamestreacysamitaire;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * This class represents a station in the Vienna U-Bahn network.
 * Each station has a name, geographic coordinates, and connections to other stations.
 */
class Station {
    // Basic station information
    String name;        // The name of the station
    double lat, lon;    // Geographic coordinates (latitude and longitude)

    // List of connections (edges) to other stations
    List<Edge> edges = new ArrayList<>();

    // Set of U-Bahn lines that pass through this station
    // Using a Set ensures each line is only counted once
    Set<String> lines = new HashSet<>();

    /**
     * Creates a new station with the given name and coordinates.
     * 
     * @param name The name of the station
     * @param lat The latitude coordinate of the station
     * @param lon The longitude coordinate of the station
     */
    public Station(String name, double lat, double lon) {
        this.name = name;
        this.lat = lat;
        this.lon = lon;
    }

    /**
     * Adds a connection (edge) from this station to another station.
     * Also records the line that this connection belongs to.
     * 
     * @param edge The Edge object representing the connection to another station
     */
    public void addEdge(Edge edge) {
        // Add the connection to the list of edges
        edges.add(edge);

        // Record the line that this connection belongs to
        lines.add(edge.line);
    }
}
