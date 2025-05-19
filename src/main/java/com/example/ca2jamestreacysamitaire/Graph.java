package com.example.ca2jamestreacysamitaire;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

// Represents the Vienna U-Bahn network as a graph of stations and connections
class Graph {
    // Maps station names to Station objects for quick lookup
    Map<String, Station> stations = new HashMap<>();

    // Adds a station to the graph if it doesn't already exist
    public void addStation(String name, double lat, double lon) {
        stations.putIfAbsent(name, new Station(name, lat, lon));
    }

    // Adds a bidirectional edge between two stations
    public void addEdge(String from, String to, double distance, String line) {
        Station stationA = stations.get(from);
        Station stationB = stations.get(to);

        if (stationA != null && stationB != null) {
            stationA.addEdge(new Edge(stationB, distance, line));
            stationB.addEdge(new Edge(stationA, distance, line));
        }
    }

    // Returns the station with the given name
    public Station get(String name) {
        return stations.get(name);
    }

    // Returns all stations in the network
    public Collection<Station> getAllStations() {
        return stations.values();
    }
}
