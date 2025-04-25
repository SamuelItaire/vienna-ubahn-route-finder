package com.example.ca2jamestreacysamitaire;


import java.util.*;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

class Station {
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