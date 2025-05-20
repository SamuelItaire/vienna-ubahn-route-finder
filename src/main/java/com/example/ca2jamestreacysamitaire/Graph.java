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
        Station stationA = stations.get(from);
        Station stationB = stations.get(to);

        if (stationA != null && stationB != null) {
            stationA.addEdge(new Edge(stationB, distance, line));
            stationB.addEdge(new Edge(stationA, distance, line));
        }
    }

    public Station get(String name) {
        return stations.get(name);
    }

    public Collection<Station> getAllStations() {
        return stations.values();
    }
}
