package com.example.ca2jamestreacysamitaire;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

class Station {
    // Basic station information
    String name;
    double lat, lon;

    List<Edge> edges = new ArrayList<>();


    Set<String> lines = new HashSet<>();

    public Station(String name, double lat, double lon) {
        this.name = name;
        this.lat = lat;
        this.lon = lon;
    }


    public void addEdge(Edge edge) {
        edges.add(edge);
        lines.add(edge.line);
    }
}
