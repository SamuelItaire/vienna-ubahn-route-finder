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

/**
 * This is the main controller class for the Vienna U-Bahn Route Finder application.
 * It handles the user interface interactions and coordinates the routing algorithms.
 * 
 * The controller allows users to:
 * - Select start and end stations
 * - Add waypoints (stations that must be visited)
 * - Add stations to avoid
 * - Choose a routing algorithm (BFS, DFS, Dijkstra, Dijkstra with penalty)
 * - Set a penalty for line changes
 * - Find and display routes on a map
 * 
 * The class uses the Graph, Station, and Edge classes to represent the U-Bahn network,
 * and the BFS, DFS, Dijkstra, and DijkstraWithPenalty classes to find routes.
 */
public class RouteController {
    // UI Components - These are injected by JavaFX from the FXML file

    @FXML
    private ComboBox<String> startBox;        // Dropdown for selecting the starting station

    @FXML
    private ComboBox<String> endBox;          // Dropdown for selecting the destination station

    @FXML
    private ComboBox<String> waypointBox;     // Dropdown for selecting waypoints to add

    @FXML
    private ComboBox<String> avoidBox;        // Dropdown for selecting stations to avoid

    @FXML
    private ComboBox<String> algorithmBox;    // Dropdown for selecting the routing algorithm

    @FXML
    private ListView<String> waypointsList;   // List view showing all selected waypoints

    @FXML
    private ListView<String> avoidList;       // List view showing all stations to avoid

    @FXML
    private TextField penaltyField;           // Text field for entering the line change penalty

    @FXML
    private TextArea resultArea;              // Text area for displaying route results as text

    @FXML
    private TreeView<String> routeTreeView;   // Tree view for displaying the route in a hierarchical format

    @FXML
    private Canvas mapCanvas;                 // Canvas for drawing the map and routes

    @FXML
    private Pane mapPane;                     // Container for the map canvas

    @FXML
    private Label distanceLabel;              // Label for displaying the total route distance

    @FXML
    private Label stationsLabel;              // Label for displaying the number of stations in the route

    @FXML
    private Label changesLabel;               // Label for displaying the number of line changes in the route

    // Data model and state

    private Graph graph = new Graph();                    // The graph representing the U-Bahn network
    private Map<String, Color> lineColors = new HashMap<>();  // Map of line names to colors for display

    // Map boundaries for drawing
    private double minLat, maxLat;    // Minimum and maximum latitude values in the network
    private double minLon, maxLon;    // Minimum and maximum longitude values in the network

    /**
     * Initializes the controller and sets up the UI components.
     * This method is automatically called by JavaFX after the FXML file is loaded.
     * It performs the following tasks:
     * 1. Loads the U-Bahn network data from the CSV file
     * 2. Sets up the colors for each U-Bahn line
     * 3. Calculates the map boundaries for drawing
     * 4. Populates the station dropdown lists
     * 5. Sets up the algorithm selection dropdown
     * 6. Initializes the UI components with default values
     * 7. Draws the empty map
     */
    @FXML
    public void initialize() {
        // Step 1: Load the U-Bahn network data from the CSV file
        // This creates all the stations and connections in our graph
        CSVLoader.loadGraphFromCSV(graph, "stations.csv");

        // Step 2: Set up the colors for each U-Bahn line
        // These colors match the official Vienna U-Bahn map colors
        lineColors.put("U1", Color.RED);      // U1 is red
        lineColors.put("U2", Color.PURPLE);   // U2 is purple
        lineColors.put("U3", Color.ORANGE);   // U3 is orange
        lineColors.put("U4", Color.GREEN);    // U4 is green
        lineColors.put("U6", Color.BROWN);    // U6 is brown

        // Step 3: Calculate the map boundaries for drawing
        // This finds the minimum and maximum latitude and longitude values
        // so we can scale the map correctly
        calculateMapBoundaries();

        // Step 4: Populate the station dropdown lists
        // First, create a sorted list of all station names
        List<String> stationNames = new ArrayList<>();
        for (Station station : graph.getAllStations()) {
            stationNames.add(station.name);
        }
        // Sort the names alphabetically for easier selection
        Collections.sort(stationNames);

        // Add the station names to all the dropdown lists
        startBox.getItems().addAll(stationNames);
        endBox.getItems().addAll(stationNames);
        waypointBox.getItems().addAll(stationNames);
        avoidBox.getItems().addAll(stationNames);

        // Step 5: Set up the algorithm selection dropdown
        // Add all the available routing algorithms with descriptions
        algorithmBox.getItems().addAll(
            "BFS (Fewest Stations)",           // Breadth-First Search finds routes with fewest stops
            "DFS (Multiple Routes)",           // Depth-First Search finds multiple possible routes
            "Dijkstra (Shortest Distance)",    // Dijkstra's algorithm finds the shortest route by distance
            "Dijkstra with Penalty"            // Modified Dijkstra that penalizes line changes
        );
        // Set the default algorithm to Dijkstra (Shortest Distance)
        algorithmBox.setValue("Dijkstra (Shortest Distance)");

        // Step 6: Initialize the UI components with default values
        // Set the default penalty for line changes
        penaltyField.setText("1.0");

        // Initialize the route tree view with a placeholder message
        routeTreeView.setRoot(new TreeItem<>("No route calculated"));
        routeTreeView.setShowRoot(true);
        routeTreeView.setCellFactory(TextFieldTreeCell.forTreeView());

        // Initialize the waypoints and avoid lists as empty observable lists
        // (Observable lists automatically update the UI when they change)
        waypointsList.setItems(FXCollections.observableArrayList());
        avoidList.setItems(FXCollections.observableArrayList());

        // Step 7: Draw the empty map
        // This draws the U-Bahn network in gray before any route is calculated
        drawEmptyMap();
    }

    /**
     * Calculates the boundaries of the map based on the stations' coordinates.
     * This is used to scale the map correctly when drawing it on the canvas.
     * The method finds the minimum and maximum latitude and longitude values
     * of all stations, and adds some padding to make the map look better.
     */
    private void calculateMapBoundaries() {
        // Initialize boundaries to extreme values
        minLat = Double.MAX_VALUE;   // Start with the highest possible value
        maxLat = Double.MIN_VALUE;   // Start with the lowest possible value
        minLon = Double.MAX_VALUE;   // Start with the highest possible value
        maxLon = Double.MIN_VALUE;   // Start with the lowest possible value

        // Find the minimum and maximum latitude and longitude of all stations
        for (Station station : graph.getAllStations()) {
            // Update minimum latitude if this station has a lower latitude
            minLat = Math.min(minLat, station.lat);

            // Update maximum latitude if this station has a higher latitude
            maxLat = Math.max(maxLat, station.lat);

            // Update minimum longitude if this station has a lower longitude
            minLon = Math.min(minLon, station.lon);

            // Update maximum longitude if this station has a higher longitude
            maxLon = Math.max(maxLon, station.lon);
        }

        // Add some padding (5% on each side) to make the map look better
        // and ensure stations aren't drawn right at the edge of the canvas
        double latPadding = (maxLat - minLat) * 0.05;  // 5% of the latitude range
        double lonPadding = (maxLon - minLon) * 0.05;  // 5% of the longitude range

        // Adjust the boundaries with the padding
        minLat -= latPadding;  // Decrease minimum latitude
        maxLat += latPadding;  // Increase maximum latitude
        minLon -= lonPadding;  // Decrease minimum longitude
        maxLon += lonPadding;  // Increase maximum longitude
    }

    /**
     * Maps a longitude value to an X coordinate on the canvas.
     * This converts a geographic longitude to a pixel position.
     * 
     * @param longitude The longitude value to map
     * @param width The width of the canvas in pixels
     * @return The X coordinate on the canvas
     */
    private double mapX(double longitude, double width) {
        // Calculate the X coordinate using a linear mapping:
        // - minLon maps to 0
        // - maxLon maps to width
        // - Values in between are scaled proportionally
        return width * (longitude - minLon) / (maxLon - minLon);
    }

    /**
     * Maps a latitude value to a Y coordinate on the canvas.
     * This converts a geographic latitude to a pixel position.
     * Note that the Y axis is inverted because in geographic coordinates,
     * north is at the top (higher latitude), but in screen coordinates,
     * the top of the screen has a lower Y value.
     * 
     * @param latitude The latitude value to map
     * @param height The height of the canvas in pixels
     * @return The Y coordinate on the canvas
     */
    private double mapY(double latitude, double height) {
        // Calculate the Y coordinate using a linear mapping:
        // - maxLat maps to 0 (top of the canvas)
        // - minLat maps to height (bottom of the canvas)
        // - Values in between are scaled proportionally
        // The formula uses (1 - ...) to invert the Y axis
        return height * (1 - (latitude - minLat) / (maxLat - minLat));
    }

    /**
     * Draws the empty U-Bahn map on the canvas.
     * This method clears the canvas and draws all the U-Bahn lines in light gray.
     * It's called when the application starts and before drawing a route.
     * The method uses the mapX and mapY functions to convert geographic coordinates
     * to canvas coordinates.
     */
    private void drawEmptyMap() {
        // Get the graphics context for drawing on the canvas
        GraphicsContext gc = mapCanvas.getGraphicsContext2D();

        // Get the dimensions of the canvas
        double width = mapCanvas.getWidth();
        double height = mapCanvas.getHeight();

        // Step 1: Clear the canvas by filling it with a light gray background
        gc.setFill(Color.LIGHTGRAY);
        gc.fillRect(0, 0, width, height);  // Fill the entire canvas

        // Step 2: Set up the drawing properties for the U-Bahn lines
        gc.setStroke(Color.GRAY);  // Use gray color for the lines
        gc.setLineWidth(1.0);      // Set the line width to 1 pixel

        // Step 3: Draw all the U-Bahn lines (connections between stations)
        for (Station station : graph.getAllStations()) {
            for (Edge edge : station.edges) {
                // To avoid drawing each connection twice (once from each end),
                // we only draw it when the source station name comes before the target station name
                // alphabetically. This is a simple way to ensure each connection is drawn exactly once.
                if (station.name.compareTo(edge.target.name) < 0) {
                    // Convert the geographic coordinates of the stations to canvas coordinates
                    double x1 = mapX(station.lon, width);         // X coordinate of the source station
                    double y1 = mapY(station.lat, height);        // Y coordinate of the source station
                    double x2 = mapX(edge.target.lon, width);     // X coordinate of the target station
                    double y2 = mapY(edge.target.lat, height);    // Y coordinate of the target station

                    // Draw a line between the two stations
                    gc.strokeLine(x1, y1, x2, y2);
                }
            }
        }
        // Note: We don't draw station names on the empty map to avoid clutter
        // Station names will be drawn when a route is displayed
    }

    /**
     * Handles the "Add" button click for waypoints.
     * This method adds the selected station from the waypoint dropdown
     * to the list of waypoints that the route must pass through.
     * It only adds the station if it's not already in the list.
     */
    @FXML
    public void handleAddWaypoint() {
        // Get the selected station from the waypoint dropdown
        String waypointStation = waypointBox.getValue();

        // Only add the station if:
        // 1. It's not null (something is selected)
        // 2. It's not empty (the selection is valid)
        // 3. It's not already in the waypoints list (avoid duplicates)
        if (waypointStation != null && 
            !waypointStation.isEmpty() && 
            !waypointsList.getItems().contains(waypointStation)) {

            // Add the station to the waypoints list
            waypointsList.getItems().add(waypointStation);
        }
        // Note: If the station is already in the list, we silently ignore the request
    }

    /**
     * Handles the "Remove Selected" button click for waypoints.
     * This method removes the selected station from the waypoints list.
     * It only removes the station if something is actually selected.
     */
    @FXML
    public void handleRemoveWaypoint() {
        // Get the selected station from the waypoints list
        String selectedStation = waypointsList.getSelectionModel().getSelectedItem();

        // Only remove the station if something is selected
        if (selectedStation != null) {
            // Remove the selected station from the waypoints list
            waypointsList.getItems().remove(selectedStation);
        }
        // Note: If nothing is selected, we silently ignore the request
    }

    /**
     * Handles the "Add" button click for stations to avoid.
     * This method adds the selected station from the avoid dropdown
     * to the list of stations that the route should avoid.
     * It only adds the station if it's not already in the list.
     */
    @FXML
    public void handleAddAvoid() {
        // Get the selected station from the avoid dropdown
        String avoidStation = avoidBox.getValue();

        // Only add the station if:
        // 1. It's not null (something is selected)
        // 2. It's not empty (the selection is valid)
        // 3. It's not already in the avoid list (avoid duplicates)
        if (avoidStation != null && 
            !avoidStation.isEmpty() && 
            !avoidList.getItems().contains(avoidStation)) {

            // Add the station to the avoid list
            avoidList.getItems().add(avoidStation);
        }
        // Note: If the station is already in the list, we silently ignore the request
    }

    /**
     * Handles the "Remove Selected" button click for stations to avoid.
     * This method removes the selected station from the avoid list.
     * It only removes the station if something is actually selected.
     */
    @FXML
    public void handleRemoveAvoid() {
        // Get the selected station from the avoid list
        String selectedStation = avoidList.getSelectionModel().getSelectedItem();

        // Only remove the station if something is selected
        if (selectedStation != null) {
            // Remove the selected station from the avoid list
            avoidList.getItems().remove(selectedStation);
        }
        // Note: If nothing is selected, we silently ignore the request
    }

    /**
     * Handles the "Find Route" button click.
     * This is the main method that coordinates the route finding process.
     * It gets the user's input (start station, end station, waypoints, stations to avoid,
     * selected algorithm, and penalty value), validates it, and then calls the
     * appropriate method to find and display the route.
     */
    @FXML
    public void handleFindRoute() {
        // Step 1: Get the selected start and end stations
        String startStation = startBox.getValue();
        String endStation = endBox.getValue();

        // Step 2: Validate that both start and end stations are selected
        if (startStation == null || endStation == null) {
            // If either is missing, show an error message and exit
            resultArea.setText("Please select start and end stations.");
            return;
        }

        // Step 3: Get the waypoints and stations to avoid from the list views
        // Convert them to appropriate collections for the routing algorithms
        List<String> waypointStations = new ArrayList<>(waypointsList.getItems());
        Set<String> stationsToAvoid = new HashSet<>(avoidList.getItems());

        // Step 4: Get the selected algorithm and penalty value
        String selectedAlgorithm = algorithmBox.getValue();

        // Default penalty value (used if the input is invalid)
        double lineChangePenalty = 1.0;

        // Try to parse the penalty value from the text field
        try {
            lineChangePenalty = Double.parseDouble(penaltyField.getText());
        } catch (NumberFormatException e) {
            // If the input is not a valid number, show a message and use the default
            resultArea.setText("Invalid penalty value. Using default of 1.0.");
            penaltyField.setText("1.0");  // Reset the field to show the default value
        }

        // Step 5: Call the appropriate method based on the selected algorithm
        if (selectedAlgorithm.startsWith("BFS")) {
            // Breadth-First Search - finds route with fewest stations
            findRouteWithBFS(startStation, endStation, waypointStations, stationsToAvoid);

        } else if (selectedAlgorithm.startsWith("DFS")) {
            // Depth-First Search - finds multiple possible routes
            findRouteWithDFS(startStation, endStation, waypointStations, stationsToAvoid);

        } else if (selectedAlgorithm.startsWith("Dijkstra with")) {
            // Dijkstra with penalty - finds shortest route considering line change penalties
            findRouteWithDijkstraPenalty(startStation, endStation, waypointStations, stationsToAvoid, lineChangePenalty);

        } else {
            // Regular Dijkstra - finds shortest route by distance
            findRouteWithDijkstra(startStation, endStation, waypointStations, stationsToAvoid);
        }

        // Note: The actual route finding, drawing, and display is handled by the
        // specific methods called above. Each method updates the UI accordingly.
    }

    /**
     * Draws a route on the map.
     * This method visualizes a route by drawing colored lines between stations,
     * with each line segment colored according to the U-Bahn line it belongs to.
     * It also draws station points and labels them with their names.
     * 
     * @param route A list of station names representing the route to draw
     */
    private void drawRoute(List<String> route) {
        // Step 1: Validate the route
        // We need at least 2 stations to draw a route (start and end)
        if (route == null || route.size() < 2) {
            return;  // Nothing to draw
        }

        // Step 2: Start with a clean map
        // Redraw the empty map to clear any previously drawn routes
        drawEmptyMap();

        // Step 3: Get the graphics context and canvas dimensions for drawing
        GraphicsContext gc = mapCanvas.getGraphicsContext2D();
        double width = mapCanvas.getWidth();
        double height = mapCanvas.getHeight();

        // Step 4: Draw each segment of the route
        // We iterate through pairs of consecutive stations in the route
        for (int i = 0; i < route.size() - 1; i++) {
            // Get the current and next station names
            String currentStationName = route.get(i);
            String nextStationName = route.get(i + 1);

            // Get the Station objects for these names
            Station currentStation = graph.get(currentStationName);
            Station nextStation = graph.get(nextStationName);

            // Step 5: Find which U-Bahn line connects these stations
            // We need to find the edge between these stations to get the line
            String lineName = null;
            for (Edge edge : currentStation.edges) {
                if (edge.target.name.equals(nextStationName)) {
                    lineName = edge.line;
                    break;  // Found the connecting line
                }
            }

            // Only proceed if we found a connecting line
            if (lineName != null) {
                // Step 6: Draw the line segment with the appropriate color
                // Get the color for this U-Bahn line (default to black if not found)
                Color lineColor = lineColors.getOrDefault(lineName, Color.BLACK);
                gc.setStroke(lineColor);
                gc.setLineWidth(3.0);  // Make the route lines thicker than the background

                // Convert station coordinates to canvas coordinates
                double x1 = mapX(currentStation.lon, width);  // Current station X
                double y1 = mapY(currentStation.lat, height); // Current station Y
                double x2 = mapX(nextStation.lon, width);     // Next station X
                double y2 = mapY(nextStation.lat, height);    // Next station Y

                // Draw the line connecting the stations
                gc.strokeLine(x1, y1, x2, y2);

                // Step 7: Draw station points as white circles
                gc.setFill(Color.WHITE);
                gc.fillOval(x1 - 4, y1 - 4, 8, 8);  // Current station circle
                gc.fillOval(x2 - 4, y2 - 4, 8, 8);  // Next station circle

                // Step 8: Draw station names next to the points
                gc.setFill(Color.BLACK);
                gc.fillText(currentStationName, x1 + 5, y1 - 5);  // Current station name

                // Only draw the last station name when we reach the end of the route
                // This avoids drawing intermediate station names multiple times
                if (i == route.size() - 2) {
                    gc.fillText(nextStationName, x2 + 5, y2 - 5);  // Last station name
                }
            }
        }
    }

    /**
     * Updates the route tree view with the calculated route.
     * This method creates a hierarchical display of the route, organized by U-Bahn lines.
     * Each line is shown as a parent item, with the station pairs on that line as child items.
     * Each station pair also shows the distance between the stations.
     * 
     * @param route A list of station names representing the route to display
     * @param algorithm The name of the algorithm used to find the route (for display purposes)
     */
    private void updateRouteTreeView(List<String> route, String algorithm) {
        // Step 1: Validate the route
        if (route == null || route.isEmpty()) {
            // If there's no valid route, show an error message in the tree view
            routeTreeView.setRoot(new TreeItem<>("No valid route found"));
            return;
        }

        // Step 2: Create the root item for the tree view
        // This shows the start and end stations of the route
        TreeItem<String> rootItem = new TreeItem<>(
            "Route from " + route.get(0) + " to " + route.get(route.size() - 1)
        );

        // Step 3: Initialize variables to track the current line
        String currentLineName = null;     // The U-Bahn line we're currently on
        TreeItem<String> currentLineItem = null;  // The tree item for the current line

        // Step 4: Process each segment of the route
        for (int i = 0; i < route.size() - 1; i++) {
            // Get the current and next station names
            String currentStationName = route.get(i);
            String nextStationName = route.get(i + 1);

            // Get the Station object for the current station
            Station currentStation = graph.get(currentStationName);

            // Step 5: Find which U-Bahn line connects these stations and the distance
            String lineName = null;
            double segmentDistance = 0;

            // Search through the edges of the current station
            for (Edge edge : currentStation.edges) {
                if (edge.target.name.equals(nextStationName)) {
                    lineName = edge.line;           // Found the line
                    segmentDistance = edge.distance;  // Get the distance
                    break;
                }
            }

            // Step 6: Create a new line item if the line changed or this is the first segment
            if (lineName != null && !lineName.equals(currentLineName)) {
                // We've changed to a new line or this is the first segment
                currentLineName = lineName;

                // Create a new tree item for this line
                currentLineItem = new TreeItem<>("Line " + lineName);

                // Add it to the root item
                rootItem.getChildren().add(currentLineItem);
            }

            // Step 7: Add this station pair to the current line item
            if (currentLineItem != null) {
                // Create a string showing the station pair and distance
                String segmentText = currentStationName + 
                                    " → " + 
                                    nextStationName + 
                                    " (" + 
                                    String.format("%.2f", segmentDistance) + 
                                    " km)";

                // Add it as a child of the current line item
                currentLineItem.getChildren().add(new TreeItem<>(segmentText));
            }
        }

        // Step 8: Set the root item and expand it to show the route
        rootItem.setExpanded(true);  // Expand the root to show the lines
        routeTreeView.setRoot(rootItem);  // Set the root of the tree view
    }

    /**
     * Calculates and displays statistics about the route.
     * This method computes the total distance, number of stations, and number of line changes
     * for a given route, and updates the corresponding labels in the UI.
     * 
     * @param route A list of station names representing the route to analyze
     */
    private void updateRouteStatistics(List<String> route) {
        // Step 1: Validate the route
        if (route == null || route.size() < 2) {
            // If there's no valid route, reset all statistics to zero
            distanceLabel.setText("0.0 km");
            stationsLabel.setText("0");
            changesLabel.setText("0");
            return;
        }

        // Step 2: Initialize variables to track statistics
        double totalDistance = 0.0;      // Total distance of the route in kilometers
        int lineChanges = 0;             // Number of times the route changes lines
        String currentLineName = null;   // The U-Bahn line we're currently on

        // Step 3: Process each segment of the route
        for (int i = 0; i < route.size() - 1; i++) {
            // Get the current and next station names
            String currentStationName = route.get(i);
            String nextStationName = route.get(i + 1);

            // Get the Station object for the current station
            Station currentStation = graph.get(currentStationName);

            // Step 4: Find the edge connecting to the next station
            // to get the line and distance information
            for (Edge edge : currentStation.edges) {
                if (edge.target.name.equals(nextStationName)) {
                    // Add this segment's distance to the total
                    totalDistance += edge.distance;

                    // Step 5: Check if this segment involves a line change
                    // A line change occurs when we move from one line to another
                    if (currentLineName != null && !edge.line.equals(currentLineName)) {
                        lineChanges++;  // Increment the line change counter
                    }

                    // Update the current line for the next iteration
                    currentLineName = edge.line;
                    break;  // Found the edge, no need to continue searching
                }
            }
        }

        // Step 6: Update the UI labels with the calculated statistics
        // Format the distance to 2 decimal places
        distanceLabel.setText(String.format("%.2f km", totalDistance));

        // The number of stations is simply the size of the route list
        stationsLabel.setText(Integer.toString(route.size()));

        // Display the number of line changes
        changesLabel.setText(Integer.toString(lineChanges));
    }

    /**
     * Finds a route using the Breadth-First Search (BFS) algorithm.
     * BFS finds the route with the fewest number of stations (stops) between
     * the start and end stations. If waypoints are specified, the route will
     * pass through all waypoints in the given order.
     * 
     * @param start The name of the starting station
     * @param end The name of the destination station
     * @param waypoints A list of station names that the route must pass through (in order)
     * @param stationsToAvoid A set of station names that the route should avoid
     */
    private void findRouteWithBFS(String start, String end, List<String> waypoints, Set<String> stationsToAvoid) {
        // Variable to store the complete route
        List<String> completeRoute;

        // Step 1: Determine if we need to handle waypoints
        if (waypoints.isEmpty()) {
            // Simple case: direct route from start to end without waypoints
            completeRoute = findBFSPath(start, end, stationsToAvoid);
        } else {
            // Complex case: route must pass through all waypoints in order

            // Initialize the route with the starting station
            completeRoute = new ArrayList<>();
            completeRoute.add(start);

            // Step 2: Find route segments through each waypoint
            String currentStation = start;
            for (String waypointStation : waypoints) {
                // Find a route from the current station to this waypoint
                List<String> routeSegment = findBFSPath(currentStation, waypointStation, stationsToAvoid);

                // Check if a valid route to this waypoint exists
                if (routeSegment.size() <= 1) {
                    // No valid route to this waypoint, show error and exit
                    resultArea.setText("No valid route found through waypoint: " + waypointStation);
                    return;
                }

                // Add all stations in this segment except the first one
                // (to avoid duplicating the current station)
                completeRoute.addAll(routeSegment.subList(1, routeSegment.size()));

                // Update the current station for the next segment
                currentStation = waypointStation;
            }

            // Step 3: Find the final segment from the last waypoint to the destination
            List<String> finalSegment = findBFSPath(currentStation, end, stationsToAvoid);

            // Check if a valid route from the last waypoint to the destination exists
            if (finalSegment.size() <= 1) {
                // No valid route to the destination, show error and exit
                resultArea.setText("No valid route found from waypoint: " + currentStation + 
                                  " to destination: " + end);
                return;
            }

            // Add all stations in the final segment except the first one
            completeRoute.addAll(finalSegment.subList(1, finalSegment.size()));
        }

        // Step 4: Validate the complete route
        if (completeRoute.size() <= 1) {
            // No valid route was found, show error and exit
            resultArea.setText("No valid route found from " + start + " to " + end);
            return;
        }

        // Step 5: Update the UI with the found route
        // Show the route as text in the result area
        resultArea.setText("Route with fewest stations:\n" + String.join(" → ", completeRoute));

        // Draw the route on the map
        drawRoute(completeRoute);

        // Update the tree view with the route details
        updateRouteTreeView(completeRoute, "BFS (Fewest Stations)");

        // Update the statistics (distance, stations, line changes)
        updateRouteStatistics(completeRoute);
    }

    /**
     * Helper method that implements the BFS algorithm to find the shortest path
     * between two stations while avoiding specified stations.
     * 
     * BFS guarantees finding the path with the fewest number of stations (stops)
     * between the start and end stations.
     * 
     * @param start The name of the starting station
     * @param end The name of the destination station
     * @param stationsToAvoid A set of station names that the path should avoid
     * @return A list of station names representing the path, or an empty list if no path exists
     */
    private List<String> findBFSPath(String start, String end, Set<String> stationsToAvoid) {
        // Step 1: Initialize the BFS data structures
        // Queue to store paths we need to explore (BFS uses a queue for first-in, first-out processing)
        Queue<List<String>> pathQueue = new LinkedList<>();

        // Set to keep track of stations we've already visited (to avoid cycles)
        Set<String> visitedStations = new HashSet<>();

        // Start with a path containing just the starting station
        pathQueue.add(List.of(start));

        // Step 2: Main BFS loop - continue until we've explored all possible paths or found the destination
        while (!pathQueue.isEmpty()) {
            // Get the next path to explore from the queue
            List<String> currentPath = pathQueue.poll();

            // Get the last station in the current path
            String currentStation = currentPath.get(currentPath.size() - 1);

            // Step 3: Check if we've reached the destination
            if (currentStation.equals(end)) {
                return currentPath;  // Found a path to the destination
            }

            // Step 4: If we haven't visited this station before, explore its connections
            if (!visitedStations.contains(currentStation)) {
                // Mark the station as visited
                visitedStations.add(currentStation);

                // Get the Station object for the current station
                Station station = graph.get(currentStation);

                // Explore all connections from this station
                for (Edge edge : station.edges) {
                    // Get the name of the next station
                    String nextStationName = edge.target.name;

                    // Only consider this station if it's not in the avoid list
                    if (!stationsToAvoid.contains(nextStationName)) {
                        // Create a new path by adding the next station to the current path
                        List<String> newPath = new ArrayList<>(currentPath);
                        newPath.add(nextStationName);

                        // Add the new path to the queue for exploration
                        pathQueue.add(newPath);
                    }
                }
            }
        }

        // Step 5: If we've explored all possible paths and haven't found the destination,
        // return an empty list to indicate that no path exists
        return List.of();
    }

    /**
     * Finds multiple routes using the Depth-First Search (DFS) algorithm.
     * DFS can find multiple possible routes between the start and end stations.
     * If waypoints are specified, the route will pass through all waypoints in the given order.
     * 
     * @param start The name of the starting station
     * @param end The name of the destination station
     * @param waypoints A list of station names that the route must pass through (in order)
     * @param stationsToAvoid A set of station names that the route should avoid
     */
    private void findRouteWithDFS(String start, String end, List<String> waypoints, Set<String> stationsToAvoid) {
        // Variable to store all the routes found
        List<List<String>> allPossibleRoutes;

        // Step 1: Determine if we need to handle waypoints
        if (waypoints.isEmpty()) {
            // Simple case: find multiple direct routes from start to end without waypoints
            // We limit to 5 routes to avoid overwhelming the user
            allPossibleRoutes = findDFSPaths(start, end, stationsToAvoid, 5);
        } else {
            // Complex case: route must pass through all waypoints in order
            // For simplicity, we'll just find one route through all waypoints

            // Initialize the route with the starting station
            List<String> singleRoute = new ArrayList<>();
            singleRoute.add(start);

            // Step 2: Find route segments through each waypoint
            String currentStation = start;
            for (String waypointStation : waypoints) {
                // Find routes from the current station to this waypoint
                // We only need one route per segment when using waypoints
                List<List<String>> routeSegments = findDFSPaths(currentStation, waypointStation, stationsToAvoid, 1);

                // Check if a valid route to this waypoint exists
                if (routeSegments.isEmpty()) {
                    // No valid route to this waypoint, show error and exit
                    resultArea.setText("No valid route found through waypoint: " + waypointStation);
                    return;
                }

                // Get the first (and only) route segment
                List<String> routeSegment = routeSegments.get(0);

                // Add all stations in this segment except the first one
                // (to avoid duplicating the current station)
                singleRoute.addAll(routeSegment.subList(1, routeSegment.size()));

                // Update the current station for the next segment
                currentStation = waypointStation;
            }

            // Step 3: Find the final segment from the last waypoint to the destination
            List<List<String>> finalSegments = findDFSPaths(currentStation, end, stationsToAvoid, 1);

            // Check if a valid route from the last waypoint to the destination exists
            if (finalSegments.isEmpty()) {
                // No valid route to the destination, show error and exit
                resultArea.setText("No valid route found from waypoint: " + currentStation + 
                                  " to destination: " + end);
                return;
            }

            // Get the first (and only) final segment
            List<String> finalSegment = finalSegments.get(0);

            // Add all stations in the final segment except the first one
            singleRoute.addAll(finalSegment.subList(1, finalSegment.size()));

            // When using waypoints, we only have one complete route
            allPossibleRoutes = List.of(singleRoute);
        }

        // Step 4: Validate that we found at least one route
        if (allPossibleRoutes.isEmpty()) {
            // No valid routes were found, show error and exit
            resultArea.setText("No valid routes found from " + start + " to " + end);
            return;
        }

        // Step 5: Update the UI with the found routes
        // Build a string showing all the routes using simple string concatenation
        // This is more beginner-friendly than using StringBuilder
        String routeDisplay = "Multiple routes found:\n\n";
        for (int i = 0; i < allPossibleRoutes.size(); i++) {
            // Add the route number
            routeDisplay = routeDisplay + "Route " + (i + 1) + ":\n";
            // Add the stations in the route, joined by arrows
            routeDisplay = routeDisplay + String.join(" → ", allPossibleRoutes.get(i)) + "\n\n";
        }

        // Show the routes as text in the result area
        resultArea.setText(routeDisplay);

        // Step 6: Display the first route on the map and in the UI
        // We only visualize the first route to avoid confusion
        List<String> firstRoute = allPossibleRoutes.get(0);

        // Draw the first route on the map
        drawRoute(firstRoute);

        // Update the tree view with the first route's details
        updateRouteTreeView(firstRoute, "DFS (Multiple Routes)");

        // Update the statistics (distance, stations, line changes) for the first route
        updateRouteStatistics(firstRoute);
    }

    /**
     * Helper method that finds multiple paths between two stations using DFS.
     * This method can be limited to return only a certain number of paths.
     * 
     * @param start The name of the starting station
     * @param end The name of the destination station
     * @param stationsToAvoid A set of station names that the paths should avoid
     * @param limit The maximum number of paths to find
     * @return A list of paths, where each path is a list of station names
     */
    private List<List<String>> findDFSPaths(String start, String end, Set<String> stationsToAvoid, int limit) {
        // Initialize the list to store all found paths
        List<List<String>> allPaths = new ArrayList<>();

        // Start the recursive DFS search
        // We begin with:
        // - An empty set of visited stations
        // - A path containing only the start station
        // - An empty result list that will be filled with paths
        dfsHelper(graph, start, end, new HashSet<>(), new ArrayList<>(List.of(start)), 
                 allPaths, stationsToAvoid, limit);

        return allPaths;
    }

    /**
     * Recursive helper method for DFS that explores all possible paths.
     * This method uses backtracking to find multiple paths between stations.
     * 
     * @param graph The graph representing the U-Bahn network
     * @param currentStation The current station being explored
     * @param endStation The destination station
     * @param visitedStations Set of stations already visited in the current path
     * @param currentPath The current path being explored
     * @param allPaths List to store all paths found
     * @param stationsToAvoid Set of stations to avoid
     * @param limit Maximum number of paths to find
     */
    private void dfsHelper(Graph graph, String currentStation, String endStation, 
                          Set<String> visitedStations, List<String> currentPath, 
                          List<List<String>> allPaths, Set<String> stationsToAvoid, int limit) {
        // Step 1: Check if we've reached the limit of paths to find
        if (allPaths.size() >= limit) {
            return;  // We've found enough paths, stop searching
        }

        // Step 2: Check if we've reached the destination
        if (currentStation.equals(endStation)) {
            // We found a path to the destination
            // Add a copy of the current path to the list of all paths
            allPaths.add(new ArrayList<>(currentPath));
            return;  // Stop exploring this path
        }

        // Step 3: Mark the current station as visited
        visitedStations.add(currentStation);

        // Step 4: Explore all connections from this station
        for (Edge edge : graph.get(currentStation).edges) {
            String nextStationName = edge.target.name;

            // Only consider stations that:
            // 1. Haven't been visited yet in this path (to avoid cycles)
            // 2. Aren't in the list of stations to avoid
            if (!visitedStations.contains(nextStationName) && 
                !stationsToAvoid.contains(nextStationName)) {

                // Add the next station to the path
                currentPath.add(nextStationName);

                // Recursively explore from the next station
                dfsHelper(graph, nextStationName, endStation, visitedStations, 
                         currentPath, allPaths, stationsToAvoid, limit);

                // Backtrack: remove the next station from the path
                // This is crucial for DFS to explore all possible paths
                currentPath.remove(currentPath.size() - 1);
            }
        }

        // Step 5: Backtrack: mark the current station as unvisited
        // This allows it to be part of other paths
        visitedStations.remove(currentStation);
    }

    /**
     * Finds the shortest route in terms of distance using Dijkstra's algorithm.
     * If waypoints are specified, the route will pass through all waypoints in the given order.
     * 
     * @param start The name of the starting station
     * @param end The name of the destination station
     * @param waypoints A list of station names that the route must pass through (in order)
     * @param stationsToAvoid A set of station names that the route should avoid
     */
    private void findRouteWithDijkstra(String start, String end, List<String> waypoints, Set<String> stationsToAvoid) {
        // Variable to store the complete route
        List<String> shortestRoute;

        // Step 1: Determine if we need to handle waypoints
        if (waypoints.isEmpty()) {
            // Simple case: direct route from start to end without waypoints
            shortestRoute = findDijkstraPath(start, end, stationsToAvoid);
        } else {
            // Complex case: route must pass through all waypoints in order

            // Initialize the route with the starting station
            shortestRoute = new ArrayList<>();
            shortestRoute.add(start);

            // Step 2: Find route segments through each waypoint
            String currentStation = start;
            for (String waypointStation : waypoints) {
                // Find the shortest path from the current station to this waypoint
                List<String> routeSegment = findDijkstraPath(currentStation, waypointStation, stationsToAvoid);

                // Check if a valid route to this waypoint exists
                if (routeSegment.size() <= 1) {
                    // No valid route to this waypoint, show error and exit
                    resultArea.setText("No valid route found through waypoint: " + waypointStation);
                    return;
                }

                // Add all stations in this segment except the first one
                // (to avoid duplicating the current station)
                shortestRoute.addAll(routeSegment.subList(1, routeSegment.size()));

                // Update the current station for the next segment
                currentStation = waypointStation;
            }

            // Step 3: Find the final segment from the last waypoint to the destination
            List<String> finalSegment = findDijkstraPath(currentStation, end, stationsToAvoid);

            // Check if a valid route from the last waypoint to the destination exists
            if (finalSegment.size() <= 1) {
                // No valid route to the destination, show error and exit
                resultArea.setText("No valid route found from waypoint: " + currentStation + 
                                  " to destination: " + end);
                return;
            }

            // Add all stations in the final segment except the first one
            shortestRoute.addAll(finalSegment.subList(1, finalSegment.size()));
        }

        // Step 4: Validate the complete route
        if (shortestRoute.size() <= 1) {
            // No valid route was found, show error and exit
            resultArea.setText("No valid route found from " + start + " to " + end);
            return;
        }

        // Step 5: Update the UI with the found route
        // Show the route as text in the result area
        resultArea.setText("Shortest route by distance:\n" + String.join(" → ", shortestRoute));

        // Draw the route on the map
        drawRoute(shortestRoute);

        // Update the tree view with the route details
        updateRouteTreeView(shortestRoute, "Dijkstra (Shortest Distance)");

        // Update the statistics (distance, stations, line changes)
        updateRouteStatistics(shortestRoute);
    }

    /**
     * Helper method that implements Dijkstra's algorithm to find the shortest path
     * between two stations while avoiding specified stations.
     * 
     * Dijkstra's algorithm guarantees finding the path with the shortest total distance
     * between the start and end stations.
     * 
     * @param start The name of the starting station
     * @param end The name of the destination station
     * @param stationsToAvoid A set of station names that the path should avoid
     * @return A list of station names representing the shortest path, or an empty list if no path exists
     */
    private List<String> findDijkstraPath(String start, String end, Set<String> stationsToAvoid) {
        // Step 1: Initialize Dijkstra's algorithm data structures
        // Map to store the shortest known distance to each station
        Map<String, Double> distances = new HashMap<>();

        // Map to store the previous station in the shortest path to each station
        Map<String, String> previousStations = new HashMap<>();

        // Priority queue to determine which station to visit next
        // Stations are ordered by their current shortest known distance from the start
        PriorityQueue<String> stationsToVisit = new PriorityQueue<>(
            Comparator.comparingDouble(station -> distances.get(station))
        );

        // Step 2: Initialize distances for all stations
        for (Station station : graph.getAllStations()) {
            // Set initial distance to infinity for all stations except the start
            distances.put(station.name, Double.MAX_VALUE);
        }
        // Distance to start station is 0
        distances.put(start, 0.0);

        // Add the start station to the priority queue
        stationsToVisit.add(start);

        // Step 3: Main Dijkstra algorithm loop
        while (!stationsToVisit.isEmpty()) {
            // Get the station with the smallest distance
            String currentStation = stationsToVisit.poll();

            // If we've reached the destination, we can stop
            if (currentStation.equals(end)) break;

            // Step 4: Explore all neighboring stations
            for (Edge edge : graph.get(currentStation).edges) {
                // Get the name of the next station
                String nextStationName = edge.target.name;

                // Skip stations that should be avoided
                if (stationsToAvoid.contains(nextStationName)) continue;

                // Calculate potential new distance to this neighbor
                double newDistance = distances.get(currentStation) + edge.distance;

                // If we found a shorter path to the neighbor
                if (newDistance < distances.get(nextStationName)) {
                    // Update the distance
                    distances.put(nextStationName, newDistance);

                    // Update the previous station
                    previousStations.put(nextStationName, currentStation);

                    // Add the neighbor to the priority queue to visit later
                    stationsToVisit.add(nextStationName);
                }
            }
        }

        // Step 5: Reconstruct the path from end to start
        LinkedList<String> shortestPath = new LinkedList<>();

        // Start from the end station and work backwards
        for (String station = end; station != null; station = previousStations.get(station)) {
            // Add each station to the front of the list to get the correct order
            shortestPath.addFirst(station);
        }

        // If the path doesn't start with the start station, it means no path was found
        if (shortestPath.isEmpty() || !shortestPath.getFirst().equals(start)) {
            return List.of();  // Return an empty list to indicate no path exists
        }

        return shortestPath;
    }

    /**
     * Finds the shortest route in terms of distance while considering penalties for line changes.
     * This method uses a modified version of Dijkstra's algorithm that adds a penalty
     * whenever a traveler has to change from one U-Bahn line to another.
     * If waypoints are specified, the route will pass through all waypoints in the given order.
     * 
     * @param start The name of the starting station
     * @param end The name of the destination station
     * @param waypoints A list of station names that the route must pass through (in order)
     * @param stationsToAvoid A set of station names that the route should avoid
     * @param penalty The penalty (in distance units) to add for each line change
     */
    private void findRouteWithDijkstraPenalty(String start, String end, List<String> waypoints, 
                                             Set<String> stationsToAvoid, double penalty) {
        // Variable to store the complete route
        List<String> optimalRoute;

        // Step 1: Determine if we need to handle waypoints
        if (waypoints.isEmpty()) {
            // Simple case: direct route from start to end without waypoints
            optimalRoute = findDijkstraPenaltyPath(start, end, stationsToAvoid, penalty);
        } else {
            // Complex case: route must pass through all waypoints in order

            // Initialize the route with the starting station
            optimalRoute = new ArrayList<>();
            optimalRoute.add(start);

            // Step 2: Find route segments through each waypoint
            String currentStation = start;
            for (String waypointStation : waypoints) {
                // Find the shortest path from the current station to this waypoint
                // considering penalties for line changes
                List<String> routeSegment = findDijkstraPenaltyPath(currentStation, waypointStation, 
                                                                   stationsToAvoid, penalty);

                // Check if a valid route to this waypoint exists
                if (routeSegment.size() <= 1) {
                    // No valid route to this waypoint, show error and exit
                    resultArea.setText("No valid route found through waypoint: " + waypointStation);
                    return;
                }

                // Add all stations in this segment except the first one
                // (to avoid duplicating the current station)
                optimalRoute.addAll(routeSegment.subList(1, routeSegment.size()));

                // Update the current station for the next segment
                currentStation = waypointStation;
            }

            // Step 3: Find the final segment from the last waypoint to the destination
            List<String> finalSegment = findDijkstraPenaltyPath(currentStation, end, stationsToAvoid, penalty);

            // Check if a valid route from the last waypoint to the destination exists
            if (finalSegment.size() <= 1) {
                // No valid route to the destination, show error and exit
                resultArea.setText("No valid route found from waypoint: " + currentStation + 
                                  " to destination: " + end);
                return;
            }

            // Add all stations in the final segment except the first one
            optimalRoute.addAll(finalSegment.subList(1, finalSegment.size()));
        }

        // Step 4: Validate the complete route
        if (optimalRoute.size() <= 1) {
            // No valid route was found, show error and exit
            resultArea.setText("No valid route found from " + start + " to " + end);
            return;
        }

        // Step 5: Update the UI with the found route
        // Show the route as text in the result area, including the penalty value
        resultArea.setText("Shortest route with line change penalty " + penalty + ":\n" + 
                          String.join(" → ", optimalRoute));

        // Draw the route on the map
        drawRoute(optimalRoute);

        // Update the tree view with the route details
        updateRouteTreeView(optimalRoute, "Dijkstra with Penalty");

        // Update the statistics (distance, stations, line changes)
        updateRouteStatistics(optimalRoute);
    }

    /**
     * Helper method that implements Dijkstra's algorithm with line change penalties
     * while avoiding specified stations.
     * 
     * This method creates a temporary graph that excludes the stations to avoid,
     * then uses the DijkstraWithPenalty class to find the shortest path on this
     * modified graph.
     * 
     * @param start The name of the starting station
     * @param end The name of the destination station
     * @param stationsToAvoid A set of station names that the path should avoid
     * @param penalty The penalty (in distance units) to add for each line change
     * @return A list of station names representing the shortest path, or an empty list if no path exists
     */
    private List<String> findDijkstraPenaltyPath(String start, String end, Set<String> stationsToAvoid, double penalty) {
        // Step 1: Check if there are any stations to avoid
        // If not, we can use the DijkstraWithPenalty algorithm directly on the full graph
        if (stationsToAvoid.isEmpty()) {
            return DijkstraWithPenalty.findPath(graph, start, end, penalty);
        }

        // Step 2: Create a temporary graph without the stations to avoid
        Graph tempGraph = new Graph();

        // Step 3: Add all stations except those to avoid to the temporary graph
        for (Station station : graph.getAllStations()) {
            if (!stationsToAvoid.contains(station.name)) {
                tempGraph.addStation(station.name, station.lat, station.lon);
            }
        }

        // Step 4: Add all edges except those to/from stations to avoid
        // This ensures that the temporary graph has the same connections as the original,
        // but without any connections to or from stations that should be avoided
        for (Station station : graph.getAllStations()) {
            if (!stationsToAvoid.contains(station.name)) {
                for (Edge edge : station.edges) {
                    if (!stationsToAvoid.contains(edge.target.name)) {
                        tempGraph.addEdge(station.name, edge.target.name, edge.distance, edge.line);
                    }
                }
            }
        }

        // Step 5: Use the DijkstraWithPenalty algorithm on the temporary graph
        // to find the shortest path that avoids the specified stations
        return DijkstraWithPenalty.findPath(tempGraph, start, end, penalty);
    }
}
