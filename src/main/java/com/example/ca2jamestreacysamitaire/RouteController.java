package com.example.ca2jamestreacysamitaire;

import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.paint.Color;
import javafx.scene.layout.Pane;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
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
    private double minLat, maxLat, minLon, maxLon;

    @FXML
    public void initialize() {
        // Load graph data
        CSVLoader.loadGraphFromCSV(graph, "stations.csv");

        // Initialize line colors
        lineColors.put("U1", Color.RED);
        lineColors.put("U2", Color.PURPLE);
        lineColors.put("U3", Color.ORANGE);
        lineColors.put("U4", Color.GREEN);
        lineColors.put("U6", Color.BROWN);

        // Find map boundaries
        calculateMapBoundaries();

        // Populate station comboboxes
        List<String> stationNames = new ArrayList<>();
        for (Station s : graph.getAllStations()) {
            stationNames.add(s.name);
        }
        Collections.sort(stationNames);

        startBox.getItems().addAll(stationNames);
        endBox.getItems().addAll(stationNames);
        waypointBox.getItems().addAll(stationNames);
        avoidBox.getItems().addAll(stationNames);

        // Initialize algorithm combobox
        algorithmBox.getItems().addAll(
            "BFS (Fewest Stations)",
            "DFS (Multiple Routes)",
            "Dijkstra (Shortest Distance)",
            "Dijkstra with Penalty"
        );
        algorithmBox.setValue("Dijkstra (Shortest Distance)");

        // Initialize penalty field
        penaltyField.setText("1.0");

        // Initialize tree view
        routeTreeView.setRoot(new TreeItem<>("No route calculated"));
        routeTreeView.setShowRoot(true);
        routeTreeView.setCellFactory(TextFieldTreeCell.forTreeView());

        // Initialize lists
        waypointsList.setItems(FXCollections.observableArrayList());
        avoidList.setItems(FXCollections.observableArrayList());

        // Draw empty map
        drawEmptyMap();
    }

    private void calculateMapBoundaries() {
        minLat = Double.MAX_VALUE;
        maxLat = Double.MIN_VALUE;
        minLon = Double.MAX_VALUE;
        maxLon = Double.MIN_VALUE;

        for (Station s : graph.getAllStations()) {
            minLat = Math.min(minLat, s.lat);
            maxLat = Math.max(maxLat, s.lat);
            minLon = Math.min(minLon, s.lon);
            maxLon = Math.max(maxLon, s.lon);
        }

        // Add some padding
        double latPadding = (maxLat - minLat) * 0.05;
        double lonPadding = (maxLon - minLon) * 0.05;
        minLat -= latPadding;
        maxLat += latPadding;
        minLon -= lonPadding;
        maxLon += lonPadding;
    }

    private double mapX(double lon, double width) {
        return width * (lon - minLon) / (maxLon - minLon);
    }

    private double mapY(double lat, double height) {
        // Invert Y axis since geographic coordinates have north at the top
        return height * (1 - (lat - minLat) / (maxLat - minLat));
    }

    private void drawEmptyMap() {
        GraphicsContext gc = mapCanvas.getGraphicsContext2D();
        double width = mapCanvas.getWidth();
        double height = mapCanvas.getHeight();

        // Clear canvas
        gc.setFill(Color.LIGHTGRAY);
        gc.fillRect(0, 0, width, height);

        // Draw all lines in light gray
        gc.setStroke(Color.GRAY);
        gc.setLineWidth(1.0);

        for (Station station : graph.getAllStations()) {
            for (Edge edge : station.edges) {
                // Draw each edge only once (when source name < target name)
                if (station.name.compareTo(edge.target.name) < 0) {
                    double x1 = mapX(station.lon, width);
                    double y1 = mapY(station.lat, height);
                    double x2 = mapX(edge.target.lon, width);
                    double y2 = mapY(edge.target.lat, height);

                    gc.strokeLine(x1, y1, x2, y2);
                }
            }
        }
    }

    @FXML
    public void handleAddWaypoint() {
        String waypoint = waypointBox.getValue();
        if (waypoint != null && !waypoint.isEmpty() && !waypointsList.getItems().contains(waypoint)) {
            waypointsList.getItems().add(waypoint);
        }
    }

    @FXML
    public void handleRemoveWaypoint() {
        String selected = waypointsList.getSelectionModel().getSelectedItem();
        if (selected != null) {
            waypointsList.getItems().remove(selected);
        }
    }

    @FXML
    public void handleAddAvoid() {
        String avoid = avoidBox.getValue();
        if (avoid != null && !avoid.isEmpty() && !avoidList.getItems().contains(avoid)) {
            avoidList.getItems().add(avoid);
        }
    }

    @FXML
    public void handleRemoveAvoid() {
        String selected = avoidList.getSelectionModel().getSelectedItem();
        if (selected != null) {
            avoidList.getItems().remove(selected);
        }
    }

    @FXML
    public void handleFindRoute() {
        String start = startBox.getValue();
        String end = endBox.getValue();

        if (start == null || end == null) {
            resultArea.setText("Please select start and end stations.");
            return;
        }

        // Get waypoints and stations to avoid
        List<String> waypoints = new ArrayList<>(waypointsList.getItems());
        Set<String> stationsToAvoid = new HashSet<>(avoidList.getItems());

        // Get algorithm and penalty
        String algorithm = algorithmBox.getValue();
        double penalty = 1.0;
        try {
            penalty = Double.parseDouble(penaltyField.getText());
        } catch (NumberFormatException e) {
            resultArea.setText("Invalid penalty value. Using default of 1.0.");
            penaltyField.setText("1.0");
        }

        // Find route based on selected algorithm
        if (algorithm.startsWith("BFS")) {
            findRouteWithBFS(start, end, waypoints, stationsToAvoid);
        } else if (algorithm.startsWith("DFS")) {
            findRouteWithDFS(start, end, waypoints, stationsToAvoid);
        } else if (algorithm.startsWith("Dijkstra with")) {
            findRouteWithDijkstraPenalty(start, end, waypoints, stationsToAvoid, penalty);
        } else {
            findRouteWithDijkstra(start, end, waypoints, stationsToAvoid);
        }
    }

    // Method to draw a route on the map
    private void drawRoute(List<String> route) {
        if (route == null || route.size() < 2) {
            return;
        }

        // First, redraw the empty map
        drawEmptyMap();

        GraphicsContext gc = mapCanvas.getGraphicsContext2D();
        double width = mapCanvas.getWidth();
        double height = mapCanvas.getHeight();

        // Draw the route
        for (int i = 0; i < route.size() - 1; i++) {
            String current = route.get(i);
            String next = route.get(i + 1);

            Station currentStation = graph.get(current);
            Station nextStation = graph.get(next);

            // Find the edge between these stations to get the line
            String line = null;
            for (Edge edge : currentStation.edges) {
                if (edge.target.name.equals(next)) {
                    line = edge.line;
                    break;
                }
            }

            if (line != null) {
                // Draw the line segment with the appropriate color
                Color color = lineColors.getOrDefault(line, Color.BLACK);
                gc.setStroke(color);
                gc.setLineWidth(3.0);

                double x1 = mapX(currentStation.lon, width);
                double y1 = mapY(currentStation.lat, height);
                double x2 = mapX(nextStation.lon, width);
                double y2 = mapY(nextStation.lat, height);

                gc.strokeLine(x1, y1, x2, y2);

                // Draw station points
                gc.setFill(Color.WHITE);
                gc.fillOval(x1 - 4, y1 - 4, 8, 8);
                gc.fillOval(x2 - 4, y2 - 4, 8, 8);

                // Draw station names
                gc.setFill(Color.BLACK);
                gc.fillText(current, x1 + 5, y1 - 5);
                if (i == route.size() - 2) {
                    gc.fillText(next, x2 + 5, y2 - 5);
                }
            }
        }
    }

    // Method to update the route tree view
    private void updateRouteTreeView(List<String> route, String algorithm) {
        if (route == null || route.isEmpty()) {
            routeTreeView.setRoot(new TreeItem<>("No valid route found"));
            return;
        }

        TreeItem<String> root = new TreeItem<>("Route from " + route.get(0) + " to " + route.get(route.size() - 1));

        String currentLine = null;
        TreeItem<String> lineItem = null;

        for (int i = 0; i < route.size() - 1; i++) {
            String current = route.get(i);
            String next = route.get(i + 1);

            Station currentStation = graph.get(current);

            // Find the edge to get the line
            String line = null;
            double distance = 0;
            for (Edge edge : currentStation.edges) {
                if (edge.target.name.equals(next)) {
                    line = edge.line;
                    distance = edge.distance;
                    break;
                }
            }

            // If line changed or first station
            if (line != null && !line.equals(currentLine)) {
                currentLine = line;
                lineItem = new TreeItem<>("Line " + line);
                root.getChildren().add(lineItem);
            }

            if (lineItem != null) {
                lineItem.getChildren().add(new TreeItem<>(current + " → " + next + " (" + String.format("%.2f", distance) + " km)"));
            }
        }

        root.setExpanded(true);
        routeTreeView.setRoot(root);
    }

    // Method to calculate route statistics
    private void updateRouteStatistics(List<String> route) {
        if (route == null || route.size() < 2) {
            distanceLabel.setText("0.0 km");
            stationsLabel.setText("0");
            changesLabel.setText("0");
            return;
        }

        double totalDistance = 0;
        int lineChanges = 0;
        String currentLine = null;

        for (int i = 0; i < route.size() - 1; i++) {
            String current = route.get(i);
            String next = route.get(i + 1);

            Station currentStation = graph.get(current);

            // Find the edge to get the line and distance
            for (Edge edge : currentStation.edges) {
                if (edge.target.name.equals(next)) {
                    totalDistance += edge.distance;

                    // Count line changes
                    if (currentLine != null && !edge.line.equals(currentLine)) {
                        lineChanges++;
                    }
                    currentLine = edge.line;
                    break;
                }
            }
        }

        distanceLabel.setText(String.format("%.2f km", totalDistance));
        stationsLabel.setText(Integer.toString(route.size()));
        changesLabel.setText(Integer.toString(lineChanges));
    }

    // Method to find route with BFS (fewest stations)
    private void findRouteWithBFS(String start, String end, List<String> waypoints, Set<String> stationsToAvoid) {
        List<String> route;

        if (waypoints.isEmpty()) {
            // Simple case: no waypoints
            route = findBFSPath(start, end, stationsToAvoid);
        } else {
            // Complex case: with waypoints
            route = new ArrayList<>();
            route.add(start);

            String current = start;
            for (String waypoint : waypoints) {
                List<String> segment = findBFSPath(current, waypoint, stationsToAvoid);
                if (segment.size() <= 1) {
                    resultArea.setText("No valid route found through waypoint: " + waypoint);
                    return;
                }
                // Add all except the first (to avoid duplication)
                route.addAll(segment.subList(1, segment.size()));
                current = waypoint;
            }

            // Final segment from last waypoint to destination
            List<String> finalSegment = findBFSPath(current, end, stationsToAvoid);
            if (finalSegment.size() <= 1) {
                resultArea.setText("No valid route found from waypoint: " + current + " to destination: " + end);
                return;
            }
            route.addAll(finalSegment.subList(1, finalSegment.size()));
        }

        if (route.size() <= 1) {
            resultArea.setText("No valid route found from " + start + " to " + end);
            return;
        }

        // Update UI
        resultArea.setText("Route with fewest stations:\n" + String.join(" → ", route));
        drawRoute(route);
        updateRouteTreeView(route, "BFS (Fewest Stations)");
        updateRouteStatistics(route);
    }

    // Helper method for BFS with stations to avoid
    private List<String> findBFSPath(String start, String end, Set<String> stationsToAvoid) {
        Queue<List<String>> queue = new LinkedList<>();
        Set<String> visited = new HashSet<>();
        queue.add(List.of(start));

        while (!queue.isEmpty()) {
            List<String> path = queue.poll();
            String last = path.get(path.size() - 1);

            if (last.equals(end)) return path;

            if (!visited.contains(last)) {
                visited.add(last);
                for (Edge edge : graph.get(last).edges) {
                    String nextStation = edge.target.name;
                    if (!stationsToAvoid.contains(nextStation)) {
                        List<String> newPath = new ArrayList<>(path);
                        newPath.add(nextStation);
                        queue.add(newPath);
                    }
                }
            }
        }
        return List.of();
    }

    // Method to find routes with DFS (multiple permutations)
    private void findRouteWithDFS(String start, String end, List<String> waypoints, Set<String> stationsToAvoid) {
        List<List<String>> allRoutes;

        if (waypoints.isEmpty()) {
            // Simple case: no waypoints
            allRoutes = findDFSPaths(start, end, stationsToAvoid, 5); // Limit to 5 routes
        } else {
            // Complex case: with waypoints
            // For simplicity, we'll just find one route through all waypoints
            List<String> route = new ArrayList<>();
            route.add(start);

            String current = start;
            for (String waypoint : waypoints) {
                List<List<String>> segments = findDFSPaths(current, waypoint, stationsToAvoid, 1);
                if (segments.isEmpty()) {
                    resultArea.setText("No valid route found through waypoint: " + waypoint);
                    return;
                }
                // Add all except the first (to avoid duplication)
                route.addAll(segments.get(0).subList(1, segments.get(0).size()));
                current = waypoint;
            }

            // Final segment from last waypoint to destination
            List<List<String>> finalSegments = findDFSPaths(current, end, stationsToAvoid, 1);
            if (finalSegments.isEmpty()) {
                resultArea.setText("No valid route found from waypoint: " + current + " to destination: " + end);
                return;
            }
            route.addAll(finalSegments.get(0).subList(1, finalSegments.get(0).size()));

            allRoutes = List.of(route);
        }

        if (allRoutes.isEmpty()) {
            resultArea.setText("No valid routes found from " + start + " to " + end);
            return;
        }

        // Update UI
        StringBuilder sb = new StringBuilder("Multiple routes found:\n\n");
        for (int i = 0; i < allRoutes.size(); i++) {
            sb.append("Route ").append(i + 1).append(":\n");
            sb.append(String.join(" → ", allRoutes.get(i))).append("\n\n");
        }
        resultArea.setText(sb.toString());

        // Draw the first route on the map
        drawRoute(allRoutes.get(0));
        updateRouteTreeView(allRoutes.get(0), "DFS (Multiple Routes)");
        updateRouteStatistics(allRoutes.get(0));
    }

    // Helper method for DFS with stations to avoid
    private List<List<String>> findDFSPaths(String start, String end, Set<String> stationsToAvoid, int limit) {
        List<List<String>> result = new ArrayList<>();
        dfsHelper(graph, start, end, new HashSet<>(), new ArrayList<>(List.of(start)), result, stationsToAvoid, limit);
        return result;
    }

    private void dfsHelper(Graph g, String current, String end, Set<String> visited, List<String> path, 
                          List<List<String>> result, Set<String> stationsToAvoid, int limit) {
        if (result.size() >= limit) return; // Limit the number of routes

        if (current.equals(end)) {
            result.add(new ArrayList<>(path));
            return;
        }

        visited.add(current);

        for (Edge edge : g.get(current).edges) {
            String nextStation = edge.target.name;
            if (!visited.contains(nextStation) && !stationsToAvoid.contains(nextStation)) {
                path.add(nextStation);
                dfsHelper(g, nextStation, end, visited, path, result, stationsToAvoid, limit);
                path.remove(path.size() - 1);
            }
        }

        visited.remove(current);
    }

    // Method to find route with Dijkstra (shortest distance)
    private void findRouteWithDijkstra(String start, String end, List<String> waypoints, Set<String> stationsToAvoid) {
        List<String> route;

        if (waypoints.isEmpty()) {
            // Simple case: no waypoints
            route = findDijkstraPath(start, end, stationsToAvoid);
        } else {
            // Complex case: with waypoints
            route = new ArrayList<>();
            route.add(start);

            String current = start;
            for (String waypoint : waypoints) {
                List<String> segment = findDijkstraPath(current, waypoint, stationsToAvoid);
                if (segment.size() <= 1) {
                    resultArea.setText("No valid route found through waypoint: " + waypoint);
                    return;
                }
                // Add all except the first (to avoid duplication)
                route.addAll(segment.subList(1, segment.size()));
                current = waypoint;
            }

            // Final segment from last waypoint to destination
            List<String> finalSegment = findDijkstraPath(current, end, stationsToAvoid);
            if (finalSegment.size() <= 1) {
                resultArea.setText("No valid route found from waypoint: " + current + " to destination: " + end);
                return;
            }
            route.addAll(finalSegment.subList(1, finalSegment.size()));
        }

        if (route.size() <= 1) {
            resultArea.setText("No valid route found from " + start + " to " + end);
            return;
        }

        // Update UI
        resultArea.setText("Shortest route by distance:\n" + String.join(" → ", route));
        drawRoute(route);
        updateRouteTreeView(route, "Dijkstra (Shortest Distance)");
        updateRouteStatistics(route);
    }

    // Helper method for Dijkstra with stations to avoid
    private List<String> findDijkstraPath(String start, String end, Set<String> stationsToAvoid) {
        Map<String, Double> dist = new HashMap<>();
        Map<String, String> prev = new HashMap<>();
        PriorityQueue<String> pq = new PriorityQueue<>(Comparator.comparingDouble(dist::get));

        for (Station s : graph.getAllStations()) {
            dist.put(s.name, Double.MAX_VALUE);
        }
        dist.put(start, 0.0);
        pq.add(start);

        while (!pq.isEmpty()) {
            String curr = pq.poll();
            if (curr.equals(end)) break;

            for (Edge e : graph.get(curr).edges) {
                String nextStation = e.target.name;
                if (stationsToAvoid.contains(nextStation)) continue;

                double alt = dist.get(curr) + e.distance;
                if (alt < dist.get(nextStation)) {
                    dist.put(nextStation, alt);
                    prev.put(nextStation, curr);
                    pq.add(nextStation);
                }
            }
        }

        LinkedList<String> path = new LinkedList<>();
        for (String at = end; at != null; at = prev.get(at)) path.addFirst(at);
        return path;
    }

    // Method to find route with Dijkstra with penalty for line changes
    private void findRouteWithDijkstraPenalty(String start, String end, List<String> waypoints, Set<String> stationsToAvoid, double penalty) {
        List<String> route;

        if (waypoints.isEmpty()) {
            // Simple case: no waypoints
            route = findDijkstraPenaltyPath(start, end, stationsToAvoid, penalty);
        } else {
            // Complex case: with waypoints
            route = new ArrayList<>();
            route.add(start);

            String current = start;
            for (String waypoint : waypoints) {
                List<String> segment = findDijkstraPenaltyPath(current, waypoint, stationsToAvoid, penalty);
                if (segment.size() <= 1) {
                    resultArea.setText("No valid route found through waypoint: " + waypoint);
                    return;
                }
                // Add all except the first (to avoid duplication)
                route.addAll(segment.subList(1, segment.size()));
                current = waypoint;
            }

            // Final segment from last waypoint to destination
            List<String> finalSegment = findDijkstraPenaltyPath(current, end, stationsToAvoid, penalty);
            if (finalSegment.size() <= 1) {
                resultArea.setText("No valid route found from waypoint: " + current + " to destination: " + end);
                return;
            }
            route.addAll(finalSegment.subList(1, finalSegment.size()));
        }

        if (route.size() <= 1) {
            resultArea.setText("No valid route found from " + start + " to " + end);
            return;
        }

        // Update UI
        resultArea.setText("Shortest route with line change penalty " + penalty + ":\n" + String.join(" → ", route));
        drawRoute(route);
        updateRouteTreeView(route, "Dijkstra with Penalty");
        updateRouteStatistics(route);
    }

    // Helper method for Dijkstra with penalty and stations to avoid
    private List<String> findDijkstraPenaltyPath(String start, String end, Set<String> stationsToAvoid, double penalty) {
        // Use the existing DijkstraWithPenalty class, but filter out stations to avoid
        if (stationsToAvoid.isEmpty()) {
            return DijkstraWithPenalty.findPath(graph, start, end, penalty);
        }

        // Create a temporary graph without the stations to avoid
        Graph tempGraph = new Graph();

        // Add all stations except those to avoid
        for (Station s : graph.getAllStations()) {
            if (!stationsToAvoid.contains(s.name)) {
                tempGraph.addStation(s.name, s.lat, s.lon);
            }
        }

        // Add all edges except those to/from stations to avoid
        for (Station s : graph.getAllStations()) {
            if (!stationsToAvoid.contains(s.name)) {
                for (Edge e : s.edges) {
                    if (!stationsToAvoid.contains(e.target.name)) {
                        tempGraph.addEdge(s.name, e.target.name, e.distance, e.line);
                    }
                }
            }
        }

        return DijkstraWithPenalty.findPath(tempGraph, start, end, penalty);
    }
}
