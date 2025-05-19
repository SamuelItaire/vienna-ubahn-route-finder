package com.example.ca2jamestreacysamitaire;

import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.paint.Color;
import javafx.scene.layout.Pane;
import javafx.collections.FXCollections;
import javafx.scene.control.cell.TextFieldTreeCell;

import java.util.*;


public class RouteController {

    @FXML
    private ComboBox<String> startBox;

    @FXML
    private ComboBox<String> endBox;

    @FXML
    private ComboBox<String> waypointBox;

    @FXML
    private ComboBox<String> avoidBox;

    @FXML
    private ComboBox<String> algorithmBox;

    @FXML
    private ListView<String> waypointsList;

    @FXML
    private ListView<String> avoidList;

    @FXML
    private TextField penaltyField;

    @FXML
    private TextArea resultArea;

    @FXML
    private TreeView<String> routeTreeView;

    @FXML
    private Canvas mapCanvas;

    @FXML
    private Pane mapPane;

    @FXML
    private Label distanceLabel;

    @FXML
    private Label stationsLabel;

    @FXML
    private Label changesLabel;

    private Graph graph = new Graph();
    private Map<String, Color> lineColors = new HashMap<>();

    private double minLat, maxLat;
    private double minLon, maxLon;

    // Initializes the controller, loads data and sets up the UI components
    @FXML
    public void initialize() {

        CSVLoader.loadGraphFromCSV(graph, "stations.csv");

        lineColors.put("U1", Color.RED);
        lineColors.put("U2", Color.PURPLE);
        lineColors.put("U3", Color.ORANGE);
        lineColors.put("U4", Color.GREEN);
        lineColors.put("U6", Color.BROWN);

        calculateMapBoundaries();

        List<String> stationNames = new ArrayList<>();
        for (Station station : graph.getAllStations()) {
            stationNames.add(station.name);
        }
        Collections.sort(stationNames);

        startBox.getItems().addAll(stationNames);
        endBox.getItems().addAll(stationNames);
        waypointBox.getItems().addAll(stationNames);
        avoidBox.getItems().addAll(stationNames);

        algorithmBox.getItems().addAll(
            "BFS (Fewest Stations)",
            "DFS (Multiple Routes)",
            "Dijkstra (Shortest Distance)",
            "Dijkstra with Penalty"
        );

        algorithmBox.setValue("Dijkstra (Shortest Distance)");

        penaltyField.setText("1.0");

        routeTreeView.setRoot(new TreeItem<>("No route calculated"));
        routeTreeView.setShowRoot(true);
        routeTreeView.setCellFactory(TextFieldTreeCell.forTreeView());

        waypointsList.setItems(FXCollections.observableArrayList());
        avoidList.setItems(FXCollections.observableArrayList());

        // Bind canvas size to its parent pane size
        mapCanvas.widthProperty().bind(mapPane.widthProperty());
        mapCanvas.heightProperty().bind(mapPane.heightProperty());

        // Add listener to redraw map when canvas size changes
        mapCanvas.widthProperty().addListener((obs, oldVal, newVal) -> {
            drawEmptyMap();
        });

        mapCanvas.heightProperty().addListener((obs, oldVal, newVal) -> {
            drawEmptyMap();
        });

        drawEmptyMap();
        GraphicsContext gc = mapCanvas.getGraphicsContext2D();
        gc.setFill(Color.rgb(144, 238, 144, 0.2));
        gc.fillRect(0, 0, mapCanvas.getWidth(), mapCanvas.getHeight());
    }

    // Calculates the geographic boundaries of the map based on station coordinates
    private void calculateMapBoundaries() {
        minLat = Double.MAX_VALUE;
        maxLat = Double.MIN_VALUE;
        minLon = Double.MAX_VALUE;
        maxLon = Double.MIN_VALUE;

        for (Station station : graph.getAllStations()) {
            minLat = Math.min(minLat, station.lat);
            maxLat = Math.max(maxLat, station.lat);
            minLon = Math.min(minLon, station.lon);
            maxLon = Math.max(maxLon, station.lon);
        }

        double latPadding = (maxLat - minLat) * 0.05;
        double lonPadding = (maxLon - minLon) * 0.05;

        minLat -= latPadding;
        maxLat += latPadding;
        minLon -= lonPadding;
        maxLon += lonPadding;
    }

    // Converts geographic longitude to X coordinate on the canvas
    private double mapX(double longitude, double width) {
        return width * (longitude - minLon) / (maxLon - minLon);
    }

    // Converts geographic latitude to Y coordinate on the canvas (inverts Y axis)
    private double mapY(double latitude, double height) {
        return height * (1 - (latitude - minLat) / (maxLat - minLat));
    }

    // Calculates the aspect ratio to maintain accurate map proportions
    private double calculateAspectRatio() {
        // Calculate the width and height of the geographic area in degrees
        double lonDiff = maxLon - minLon;
        double latDiff = maxLat - minLat;

        // Convert to approximate distances (at Vienna's latitude ~48°)
        // 1 degree of longitude at 48° latitude is about 74 km
        // 1 degree of latitude is about 111 km
        double cosLat = Math.cos(Math.toRadians((maxLat + minLat) / 2));
        double lonDistanceFactor = 111.0 * cosLat; // km per degree longitude at this latitude
        double latDistanceFactor = 111.0; // km per degree latitude

        // Calculate actual distances
        double widthKm = lonDiff * lonDistanceFactor;
        double heightKm = latDiff * latDistanceFactor;

        // Return width/height ratio
        return widthKm / heightKm;
    }

    // Draws the base map with all stations and connections
    private void drawEmptyMap() {
        GraphicsContext gc = mapCanvas.getGraphicsContext2D();

        double canvasWidth = mapCanvas.getWidth();
        double canvasHeight = mapCanvas.getHeight();

        // Calculate the aspect ratio for accurate map scaling
        double mapAspectRatio = calculateAspectRatio();
        double canvasAspectRatio = canvasWidth / canvasHeight;

        // Determine the actual drawing area to maintain correct proportions
        double drawWidth, drawHeight;
        double offsetX = 0, offsetY = 0;

        if (canvasAspectRatio > mapAspectRatio) {
            // Canvas is wider than needed - use full height and center horizontally
            drawHeight = canvasHeight;
            drawWidth = drawHeight * mapAspectRatio;
            offsetX = (canvasWidth - drawWidth) / 2;
        } else {
            // Canvas is taller than needed - use full width and center vertically
            drawWidth = canvasWidth;
            drawHeight = drawWidth / mapAspectRatio;
            offsetY = (canvasHeight - drawHeight) / 2;
        }

        gc.setFill(Color.LIGHTGRAY);
        gc.fillRect(0, 0, canvasWidth, canvasHeight);

        gc.setLineWidth(1.0);

        // Draw all connections
        for (Station station : graph.getAllStations()) {
            for (Edge edge : station.edges) {
                if (station.name.compareTo(edge.target.name) < 0) {
                    // Map coordinates to the adjusted drawing area
                    double x1 = mapX(station.lon, drawWidth) + offsetX;
                    double y1 = mapY(station.lat, drawHeight) + offsetY;
                    double x2 = mapX(edge.target.lon, drawWidth) + offsetX;
                    double y2 = mapY(edge.target.lat, drawHeight) + offsetY;

                    // Use line-specific colors with transparency
                    Color lineColor = lineColors.getOrDefault(edge.line, Color.GRAY);
                    // Create a slightly transparent version of the color
                    Color transparentColor = new Color(
                        lineColor.getRed(), 
                        lineColor.getGreen(), 
                        lineColor.getBlue(), 
                        0.4 
                    );

                    gc.setStroke(transparentColor);
                    gc.strokeLine(x1, y1, x2, y2);
                }
            }
        }

        // Then draw a dot for each station
        for (Station station : graph.getAllStations()) {
            double x = mapX(station.lon, drawWidth) + offsetX;
            double y = mapY(station.lat, drawHeight) + offsetY;

            // Draw a small circle for each station
            double markerSize = Math.max(3, Math.min(6, canvasWidth / 200));
            double halfMarker = markerSize / 2;

            gc.setFill(Color.WHITE);
            gc.fillOval(x - halfMarker, y - halfMarker, markerSize, markerSize);
            gc.setStroke(Color.BLACK);
            gc.strokeOval(x - halfMarker, y - halfMarker, markerSize, markerSize);
        }
    }

    // Adds a station to the waypoints list if it's not already there
    @FXML
    public void handleAddWaypoint() {
        String waypointStation = waypointBox.getValue();

        if (waypointStation != null && 
            !waypointStation.isEmpty() && 
            !waypointsList.getItems().contains(waypointStation)) {

            waypointsList.getItems().add(waypointStation);
        }
    }

    // Removes the selected station from the waypoints list
    @FXML
    public void handleRemoveWaypoint() {
        String selectedStation = waypointsList.getSelectionModel().getSelectedItem();

        if (selectedStation != null) {
            waypointsList.getItems().remove(selectedStation);
        }
    }

    // Adds a station to the avoid list if it's not already there
    @FXML
    public void handleAddAvoid() {
        String avoidStation = avoidBox.getValue();

        if (avoidStation != null && 
            !avoidStation.isEmpty() && 
            !avoidList.getItems().contains(avoidStation)) {

            avoidList.getItems().add(avoidStation);
        }
    }

    // Removes the selected station from the avoid list
    @FXML
    public void handleRemoveAvoid() {
        String selectedStation = avoidList.getSelectionModel().getSelectedItem();

        if (selectedStation != null) {
            avoidList.getItems().remove(selectedStation);
        }
    }

    // Main method that handles the Find Route button click and calls the appropriate routing algorithm
    @FXML
    public void handleFindRoute() {
        String startStation = startBox.getValue();
        String endStation = endBox.getValue();

        if (startStation == null || endStation == null) {
            resultArea.setText("Please select start and end stations.");
            return;
        }

        List<String> waypointStations = new ArrayList<>(waypointsList.getItems());
        Set<String> stationsToAvoid = new HashSet<>(avoidList.getItems());

        String selectedAlgorithm = algorithmBox.getValue();

        double lineChangePenalty = 1.0;

        try {
            lineChangePenalty = Double.parseDouble(penaltyField.getText());
        } catch (NumberFormatException e) {
            resultArea.setText("Invalid penalty value. Using default of 1.0.");
            penaltyField.setText("1.0");
        }

        if (selectedAlgorithm.startsWith("BFS")) {
            findRouteWithBFS(startStation, endStation, waypointStations, stationsToAvoid);

        } else if (selectedAlgorithm.startsWith("DFS")) {
            findRouteWithDFS(startStation, endStation, waypointStations, stationsToAvoid);

        } else if (selectedAlgorithm.startsWith("Dijkstra with")) {
            findRouteWithDijkstraPenalty(startStation, endStation, waypointStations, stationsToAvoid, lineChangePenalty);

        } else {
            findRouteWithDijkstra(startStation, endStation, waypointStations, stationsToAvoid);
        }

        // Add a subtle green overlay to highlight the map area
        GraphicsContext gc = mapCanvas.getGraphicsContext2D();

        // We don't need to recalculate the drawing area here since drawRoute already does that
        // and the green overlay should be applied to the entire canvas as a background effect
        gc.setFill(Color.rgb(144, 238, 144, 0.2)); // Light green with 20% opacity
        gc.fillRect(0, 0, mapCanvas.getWidth(), mapCanvas.getHeight());
    }

    // Visualizes a route on the map by drawing colored lines between stations
    private void drawRoute(List<String> route) {
        if (route == null || route.size() < 2) {
            return;
        }

        drawEmptyMap();

        GraphicsContext gc = mapCanvas.getGraphicsContext2D();
        double canvasWidth = mapCanvas.getWidth();
        double canvasHeight = mapCanvas.getHeight();

        // Calculate the aspect ratio for accurate map scaling
        double mapAspectRatio = calculateAspectRatio();
        double canvasAspectRatio = canvasWidth / canvasHeight;

        // Determine the actual drawing area to maintain correct proportions
        double drawWidth, drawHeight;
        double offsetX = 0, offsetY = 0;

        if (canvasAspectRatio > mapAspectRatio) {
            // Canvas is wider than needed - use full height and center horizontally
            drawHeight = canvasHeight;
            drawWidth = drawHeight * mapAspectRatio;
            offsetX = (canvasWidth - drawWidth) / 2;
        } else {
            // Canvas is taller than needed - use full width and center vertically
            drawWidth = canvasWidth;
            drawHeight = drawWidth / mapAspectRatio;
            offsetY = (canvasHeight - drawHeight) / 2;
        }

        for (int i = 0; i < route.size() - 1; i++) {
            String currentStationName = route.get(i);
            String nextStationName = route.get(i + 1);

            Station currentStation = graph.get(currentStationName);
            Station nextStation = graph.get(nextStationName);

            String lineName = null;
            for (Edge edge : currentStation.edges) {
                if (edge.target.name.equals(nextStationName)) {
                    lineName = edge.line;
                    break;
                }
            }

            if (lineName != null) {
                Color lineColor = lineColors.getOrDefault(lineName, Color.BLACK);
                gc.setStroke(lineColor);
                gc.setLineWidth(3.0);

                // Map coordinates to the adjusted drawing area
                double x1 = mapX(currentStation.lon, drawWidth) + offsetX;
                double y1 = mapY(currentStation.lat, drawHeight) + offsetY;
                double x2 = mapX(nextStation.lon, drawWidth) + offsetX;
                double y2 = mapY(nextStation.lat, drawHeight) + offsetY;

                gc.strokeLine(x1, y1, x2, y2);

                gc.setFill(Color.WHITE);
                gc.fillOval(x1 - 4, y1 - 4, 8, 8);
                gc.fillOval(x2 - 4, y2 - 4, 8, 8);

                gc.setFill(Color.BLACK);
                gc.fillText(currentStationName, x1 + 5, y1 - 5);

                if (i == route.size() - 2) {
                    gc.fillText(nextStationName, x2 + 5, y2 - 5);
                }
            }
        }
    }

    // Creates a hierarchical display of the route organized by U-Bahn lines
    private void updateRouteTreeView(List<String> route, String algorithm) {
        if (route == null || route.isEmpty()) {
            routeTreeView.setRoot(new TreeItem<>("No valid route found"));
            return;
        }

        TreeItem<String> rootItem = new TreeItem<>(
            "Route from " + route.get(0) + " to " + route.get(route.size() - 1)
        );

        String currentLineName = null;
        TreeItem<String> currentLineItem = null;

        for (int i = 0; i < route.size() - 1; i++) {
            String currentStationName = route.get(i);
            String nextStationName = route.get(i + 1);

            Station currentStation = graph.get(currentStationName);

            String lineName = null;
            double segmentDistance = 0;

            for (Edge edge : currentStation.edges) {
                if (edge.target.name.equals(nextStationName)) {
                    lineName = edge.line;
                    segmentDistance = edge.distance;
                    break;
                }
            }

            // Create a new line item when the line changes
            if (lineName != null && !lineName.equals(currentLineName)) {
                currentLineName = lineName;

                currentLineItem = new TreeItem<>("Line " + lineName);

                rootItem.getChildren().add(currentLineItem);
            }

            if (currentLineItem != null) {
                String segmentText = currentStationName + 
                                    " → " + 
                                    nextStationName + 
                                    " (" + 
                                    String.format("%.2f", segmentDistance) + 
                                    " km)";

                currentLineItem.getChildren().add(new TreeItem<>(segmentText));
            }
        }

        rootItem.setExpanded(true);
        routeTreeView.setRoot(rootItem);
    }

    // Calculates and displays statistics about the route (distance, stations, line changes)
    private void updateRouteStatistics(List<String> route) {
        if (route == null || route.size() < 2) {
            distanceLabel.setText("0.0 km");
            stationsLabel.setText("0");
            changesLabel.setText("0");
            return;
        }

        double totalDistance = 0.0;
        int lineChanges = 0;
        String currentLineName = null;

        for (int i = 0; i < route.size() - 1; i++) {
            String currentStationName = route.get(i);
            String nextStationName = route.get(i + 1);

            Station currentStation = graph.get(currentStationName);

            for (Edge edge : currentStation.edges) {
                if (edge.target.name.equals(nextStationName)) {
                    totalDistance += edge.distance;

                    if (currentLineName != null && !edge.line.equals(currentLineName)) {
                        lineChanges++;
                    }

                    currentLineName = edge.line;
                    break;
                }
            }
        }

        distanceLabel.setText(String.format("%.2f km", totalDistance));
        stationsLabel.setText(Integer.toString(route.size()));
        changesLabel.setText(Integer.toString(lineChanges));
    }

    // Finds a route with the fewest number of stations using BFS algorithm
    private void findRouteWithBFS(String start, String end, List<String> waypoints, Set<String> stationsToAvoid) {
        List<String> completeRoute;

        if (waypoints.isEmpty()) {
            // Direct route without waypoints
            completeRoute = findBFSPath(start, end, stationsToAvoid);
        } else {
            // Route through waypoints in order
            completeRoute = new ArrayList<>();
            completeRoute.add(start);

            String currentStation = start;
            for (String waypointStation : waypoints) {
                List<String> routeSegment = findBFSPath(currentStation, waypointStation, stationsToAvoid);

                if (routeSegment.size() <= 1) {
                    resultArea.setText("No valid route found through waypoint: " + waypointStation);
                    return;
                }

                completeRoute.addAll(routeSegment.subList(1, routeSegment.size()));

                currentStation = waypointStation;
            }

            List<String> finalSegment = findBFSPath(currentStation, end, stationsToAvoid);

            if (finalSegment.size() <= 1) {
                resultArea.setText("No valid route found from waypoint: " + currentStation + 
                                  " to destination: " + end);
                return;
            }

            completeRoute.addAll(finalSegment.subList(1, finalSegment.size()));
        }

        if (completeRoute.size() <= 1) {
            resultArea.setText("No valid route found from " + start + " to " + end);
            return;
        }

        resultArea.setText("Route with fewest stations:\n" + String.join(" → ", completeRoute));

        drawRoute(completeRoute);

        updateRouteTreeView(completeRoute, "BFS (Fewest Stations)");

        updateRouteStatistics(completeRoute);
    }

    // Implements BFS algorithm to find the path with fewest stations between two points
    private List<String> findBFSPath(String start, String end, Set<String> stationsToAvoid) {
        Queue<List<String>> pathQueue = new LinkedList<>();
        Set<String> visitedStations = new HashSet<>();
        pathQueue.add(List.of(start));

        while (!pathQueue.isEmpty()) {
            List<String> currentPath = pathQueue.poll();
            String currentStation = currentPath.get(currentPath.size() - 1);

            if (currentStation.equals(end)) {
                return currentPath;
            }

            if (!visitedStations.contains(currentStation)) {
                visitedStations.add(currentStation);
                Station station = graph.get(currentStation);

                for (Edge edge : station.edges) {
                    String nextStationName = edge.target.name;

                    if (!stationsToAvoid.contains(nextStationName)) {
                        List<String> newPath = new ArrayList<>(currentPath);
                        newPath.add(nextStationName);
                        pathQueue.add(newPath);
                    }
                }
            }
        }

        return List.of();
    }

    // Finds multiple possible routes using DFS algorithm
    private void findRouteWithDFS(String start, String end, List<String> waypoints, Set<String> stationsToAvoid) {
        List<List<String>> allPossibleRoutes;

        if (waypoints.isEmpty()) {
            // Find up to 5 routes without waypoints
            allPossibleRoutes = findDFSPaths(start, end, stationsToAvoid, 5);
        } else {
            // Route through waypoints in order
            List<String> singleRoute = new ArrayList<>();
            singleRoute.add(start);

            String currentStation = start;
            for (String waypointStation : waypoints) {
                List<List<String>> routeSegments = findDFSPaths(currentStation, waypointStation, stationsToAvoid, 1);

                if (routeSegments.isEmpty()) {
                    resultArea.setText("No valid route found through waypoint: " + waypointStation);
                    return;
                }

                List<String> routeSegment = routeSegments.get(0);

                singleRoute.addAll(routeSegment.subList(1, routeSegment.size()));

                currentStation = waypointStation;
            }

            List<List<String>> finalSegments = findDFSPaths(currentStation, end, stationsToAvoid, 1);

            if (finalSegments.isEmpty()) {
                resultArea.setText("No valid route found from waypoint: " + currentStation + 
                                  " to destination: " + end);
                return;
            }

            List<String> finalSegment = finalSegments.get(0);

            singleRoute.addAll(finalSegment.subList(1, finalSegment.size()));

            allPossibleRoutes = List.of(singleRoute);
        }

        if (allPossibleRoutes.isEmpty()) {
            resultArea.setText("No valid routes found from " + start + " to " + end);
            return;
        }

        String routeDisplay = "Multiple routes found:\n\n";
        for (int i = 0; i < allPossibleRoutes.size(); i++) {
            routeDisplay = routeDisplay + "Route " + (i + 1) + ":\n";
            routeDisplay = routeDisplay + String.join(" → ", allPossibleRoutes.get(i)) + "\n\n";
        }

        resultArea.setText(routeDisplay);

        List<String> firstRoute = allPossibleRoutes.get(0);

        drawRoute(firstRoute);

        updateRouteTreeView(firstRoute, "DFS (Multiple Routes)");

        updateRouteStatistics(firstRoute);
    }

    // Finds multiple paths between two stations using DFS with a limit on the number of paths
    private List<List<String>> findDFSPaths(String start, String end, Set<String> stationsToAvoid, int limit) {
        List<List<String>> allPaths = new ArrayList<>();

        dfsHelper(graph, start, end, new HashSet<>(), new ArrayList<>(List.of(start)), 
                 allPaths, stationsToAvoid, limit);

        return allPaths;
    }

    // Recursive helper method for DFS that explores all possible paths using backtracking
    private void dfsHelper(Graph graph, String currentStation, String endStation, 
                          Set<String> visitedStations, List<String> currentPath, 
                          List<List<String>> allPaths, Set<String> stationsToAvoid, int limit) {
        if (allPaths.size() >= limit) {
            return;
        }

        if (currentStation.equals(endStation)) {
            allPaths.add(new ArrayList<>(currentPath));
            return;
        }

        visitedStations.add(currentStation);

        for (Edge edge : graph.get(currentStation).edges) {
            String nextStationName = edge.target.name;

            if (!visitedStations.contains(nextStationName) && 
                !stationsToAvoid.contains(nextStationName)) {

                currentPath.add(nextStationName);

                dfsHelper(graph, nextStationName, endStation, visitedStations, 
                         currentPath, allPaths, stationsToAvoid, limit);

                currentPath.remove(currentPath.size() - 1);
            }
        }

        visitedStations.remove(currentStation);
    }

    // Finds the shortest route in terms of distance using Dijkstra's algorithm
    private void findRouteWithDijkstra(String start, String end, List<String> waypoints, Set<String> stationsToAvoid) {
        List<String> shortestRoute;

        if (waypoints.isEmpty()) {
            // Direct route without waypoints
            shortestRoute = findDijkstraPath(start, end, stationsToAvoid);
        } else {
            // Route through waypoints in order
            shortestRoute = new ArrayList<>();
            shortestRoute.add(start);

            String currentStation = start;
            for (String waypointStation : waypoints) {
                List<String> routeSegment = findDijkstraPath(currentStation, waypointStation, stationsToAvoid);

                if (routeSegment.size() <= 1) {
                    resultArea.setText("No valid route found through waypoint: " + waypointStation);
                    return;
                }

                shortestRoute.addAll(routeSegment.subList(1, routeSegment.size()));

                currentStation = waypointStation;
            }

            List<String> finalSegment = findDijkstraPath(currentStation, end, stationsToAvoid);

            if (finalSegment.size() <= 1) {
                resultArea.setText("No valid route found from waypoint: " + currentStation + 
                                  " to destination: " + end);
                return;
            }

            shortestRoute.addAll(finalSegment.subList(1, finalSegment.size()));
        }

        if (shortestRoute.size() <= 1) {
            resultArea.setText("No valid route found from " + start + " to " + end);
            return;
        }

        resultArea.setText("Shortest route by distance:\n" + String.join(" → ", shortestRoute));

        drawRoute(shortestRoute);

        updateRouteTreeView(shortestRoute, "Dijkstra (Shortest Distance)");

        updateRouteStatistics(shortestRoute);
    }

    // Implements Dijkstra's algorithm to find the shortest path between two stations
    private List<String> findDijkstraPath(String start, String end, Set<String> stationsToAvoid) {
        Map<String, Double> distances = new HashMap<>();
        Map<String, String> previousStations = new HashMap<>();
        PriorityQueue<String> stationsToVisit = new PriorityQueue<>(
            Comparator.comparingDouble(station -> distances.get(station))
        );

        for (Station station : graph.getAllStations()) {
            distances.put(station.name, Double.MAX_VALUE);
        }
        distances.put(start, 0.0);

        stationsToVisit.add(start);

        while (!stationsToVisit.isEmpty()) {
            String currentStation = stationsToVisit.poll();

            if (currentStation.equals(end)) break;

            for (Edge edge : graph.get(currentStation).edges) {
                String nextStationName = edge.target.name;

                if (stationsToAvoid.contains(nextStationName)) continue;

                double newDistance = distances.get(currentStation) + edge.distance;

                if (newDistance < distances.get(nextStationName)) {
                    distances.put(nextStationName, newDistance);
                    previousStations.put(nextStationName, currentStation);
                    stationsToVisit.add(nextStationName);
                }
            }
        }

        LinkedList<String> shortestPath = new LinkedList<>();

        for (String station = end; station != null; station = previousStations.get(station)) {
            shortestPath.addFirst(station);
        }

        if (shortestPath.isEmpty() || !shortestPath.getFirst().equals(start)) {
            return List.of();
        }

        return shortestPath;
    }

    // Finds the shortest route while considering penalties for line changes
    private void findRouteWithDijkstraPenalty(String start, String end, List<String> waypoints, 
                                             Set<String> stationsToAvoid, double penalty) {
        List<String> optimalRoute;

        if (waypoints.isEmpty()) {
            // Direct route without waypoints
            optimalRoute = findDijkstraPenaltyPath(start, end, stationsToAvoid, penalty);
        } else {
            // Route through waypoints in order
            optimalRoute = new ArrayList<>();
            optimalRoute.add(start);

            String currentStation = start;
            for (String waypointStation : waypoints) {
                List<String> routeSegment = findDijkstraPenaltyPath(currentStation, waypointStation, 
                                                                   stationsToAvoid, penalty);

                if (routeSegment.size() <= 1) {
                    resultArea.setText("No valid route found through waypoint: " + waypointStation);
                    return;
                }

                optimalRoute.addAll(routeSegment.subList(1, routeSegment.size()));

                currentStation = waypointStation;
            }

            List<String> finalSegment = findDijkstraPenaltyPath(currentStation, end, stationsToAvoid, penalty);

            if (finalSegment.size() <= 1) {
                resultArea.setText("No valid route found from waypoint: " + currentStation + 
                                  " to destination: " + end);
                return;
            }

            optimalRoute.addAll(finalSegment.subList(1, finalSegment.size()));
        }

        if (optimalRoute.size() <= 1) {
            resultArea.setText("No valid route found from " + start + " to " + end);
            return;
        }

        resultArea.setText("Shortest route with line change penalty " + penalty + ":\n" + 
                          String.join(" → ", optimalRoute));

        drawRoute(optimalRoute);

        updateRouteTreeView(optimalRoute, "Dijkstra with Penalty");

        updateRouteStatistics(optimalRoute);
    }

    // Implements Dijkstra's algorithm with line change penalties
    private List<String> findDijkstraPenaltyPath(String start, String end, Set<String> stationsToAvoid, double penalty) {
        if (stationsToAvoid.isEmpty()) {
            return DijkstraWithPenalty.findPath(graph, start, end, penalty);
        }

        Graph tempGraph = new Graph();

        for (Station station : graph.getAllStations()) {
            if (!stationsToAvoid.contains(station.name)) {
                tempGraph.addStation(station.name, station.lat, station.lon);
            }
        }

        for (Station station : graph.getAllStations()) {
            if (!stationsToAvoid.contains(station.name)) {
                for (Edge edge : station.edges) {
                    if (!stationsToAvoid.contains(edge.target.name)) {
                        tempGraph.addEdge(station.name, edge.target.name, edge.distance, edge.line);
                    }
                }
            }
        }

        return DijkstraWithPenalty.findPath(tempGraph, start, end, penalty);
    }
}
