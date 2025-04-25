package com.example.ca2jamestreacysamitaire;

import java.io.File;
import java.util.Scanner;

/**
 * This class is responsible for loading the Vienna U-Bahn network data from a CSV file
 * and building the graph representation of the network.
 * 
 * The CSV file should have the following format:
 * from_station, lat1, lon1, to_station, lat2, lon2, line_name
 * 
 * For example:
 * Stephansplatz, 48.2083, 16.3736, Karlsplatz, 48.2008, 16.3694, U1
 */
class CSVLoader {
    /**
     * Loads the U-Bahn network data from a CSV file and builds the graph.
     * 
     * @param graph The graph to populate with stations and connections
     * @param path The path to the CSV file
     */
    public static void loadGraphFromCSV(Graph graph, String path) {
        try (Scanner scanner = new Scanner(new File(path))) {
            // Read the file line by line
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();

                // Skip blank lines and comments (lines starting with #)
                if (line.isBlank() || line.startsWith("#")) continue;

                // Split the line into parts using comma as delimiter
                String[] parts = line.split(",");

                // Check if the line has the correct number of parts
                if (parts.length == 7) {
                    // Extract data from the CSV line
                    String fromStation = parts[0].trim();
                    double latitude1 = Double.parseDouble(parts[1]);
                    double longitude1 = Double.parseDouble(parts[2]);
                    String toStation = parts[3].trim();
                    double latitude2 = Double.parseDouble(parts[4]);
                    double longitude2 = Double.parseDouble(parts[5]);
                    String lineName = parts[6].trim();

                    // Add the stations to the graph
                    graph.addStation(fromStation, latitude1, longitude1);
                    graph.addStation(toStation, latitude2, longitude2);

                    // Calculate the Euclidean distance between the stations
                    // This is a simple approximation of the actual distance
                    double distance = Math.sqrt(
                        Math.pow(latitude1 - latitude2, 2) + 
                        Math.pow(longitude1 - longitude2, 2)
                    );

                    // Add the connection between the stations
                    graph.addEdge(fromStation, toStation, distance, lineName);
                }
            }
        } catch (Exception e) {
            // Print an error message if something goes wrong
            System.out.println("Error loading CSV: " + e.getMessage());
        }
    }
}
