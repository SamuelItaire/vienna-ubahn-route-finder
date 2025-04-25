package com.example.ca2jamestreacysamitaire;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

class Graph {
    Map<String, Station> stations = new HashMap<>();

    public void addStation(String name, double lat, double lon) {
        stations.putIfAbsent(name, new Station(name, lat, lon));
    }

    public void addEdge(String from, String to, double distance, String line) {
        Station a = stations.get(from);
        Station b = stations.get(to);
        a.addEdge(new Edge(b, distance, line));
        b.addEdge(new Edge(a, distance, line));
    }

    public Station get(String name) {
        return stations.get(name);
    }

    public Collection<Station> getAllStations() {
        return stations.values();
    }
}
