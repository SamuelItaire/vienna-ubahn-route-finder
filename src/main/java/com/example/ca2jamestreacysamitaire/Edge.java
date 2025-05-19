package com.example.ca2jamestreacysamitaire;

// Represents a connection to another station on a specific U-Bahn line
class Edge {
    Station target;   // Connected station
    double distance;  // Distance in kilometers
    String line;      // U-Bahn line (e.g., "U1", "U2")

    public Edge(Station target, double distance, String line) {
        this.target = target;
        this.distance = distance;
        this.line = line;
    }
}
