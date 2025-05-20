package com.example.ca2jamestreacysamitaire;

class Edge {
    Station target;
    double distance;
    String line;

    public Edge(Station target, double distance, String line) {
        this.target = target;
        this.distance = distance;
        this.line = line;
    }
}
