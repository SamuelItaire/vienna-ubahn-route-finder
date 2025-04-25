package com.example.ca2jamestreacysamitaire;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.util.List;

public class RouteController {
    @FXML
    private ComboBox<String> startBox;

    @FXML
    private ComboBox<String> endBox;

    @FXML
    private TextField penaltyField;

    @FXML
    private TextArea resultArea;

    private Graph graph = new Graph();

    @FXML
    public void initialize() {
        CSVLoader.loadGraphFromCSV(graph, "stations.csv");
        for (Station s : graph.getAllStations()) {
            startBox.getItems().add(s.name);
            endBox.getItems().add(s.name);
        }
    }

    @FXML
    public void handleFindRoute() {
        String start = startBox.getValue();
        String end = endBox.getValue();
        double penalty = Double.parseDouble(penaltyField.getText());

        List<String> path = DijkstraWithPenalty.findPath(graph, start, end, penalty);
        resultArea.setText(String.join(" -> ", path));
    }
}
