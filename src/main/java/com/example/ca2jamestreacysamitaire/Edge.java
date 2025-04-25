package com.example.ca2jamestreacysamitaire;

/**
 * This class represents a connection (edge) between two stations in the Vienna U-Bahn network.
 * Each edge has a target station, a distance, and a line (U1, U2, etc.).
 */
class Edge {
    Station target;   // The station this edge connects to
    double distance;  // The distance between the stations (in kilometers)
    String line;      // The U-Bahn line (e.g., "U1", "U2") that this connection belongs to

    /**
     * Creates a new edge (connection) to another station.
     * 
     * @param target The station this edge connects to
     * @param distance The distance between the stations (in kilometers)
     * @param line The U-Bahn line (e.g., "U1", "U2") that this connection belongs to
     */
    public Edge(Station target, double distance, String line) {
        this.target = target;
        this.distance = distance;
        this.line = line;
    }
}
