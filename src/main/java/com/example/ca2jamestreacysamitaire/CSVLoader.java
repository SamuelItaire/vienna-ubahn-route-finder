package com.example.ca2jamestreacysamitaire;

import java.io.File;
import java.util.Scanner;

class CSVLoader {
    // Loads the U-Bahn network data from a CSV file
    // Format: from_station, lat1, lon1, to_station, lat2, lon2, line_name
    public static void loadGraphFromCSV(Graph graph, String path) {
        try (Scanner scanner = new Scanner(new File(path))) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();

                if (line.isBlank() || line.startsWith("#")) continue;

                String[] parts = line.split(",");

                if (parts.length == 7) {
                    String fromStation = parts[0].trim();
                    double latitude1 = Double.parseDouble(parts[1]);
                    double longitude1 = Double.parseDouble(parts[2]);
                    String toStation = parts[3].trim();
                    double latitude2 = Double.parseDouble(parts[4]);
                    double longitude2 = Double.parseDouble(parts[5]);
                    String lineName = parts[6].trim();

                    graph.addStation(fromStation, latitude1, longitude1);
                    graph.addStation(toStation, latitude2, longitude2);

                    // Approximate distance between the two stations
                    double distance = Math.sqrt(
                            Math.pow(latitude1 - latitude2, 2) +
                                    Math.pow(longitude1 - longitude2, 2)
                    );

                    graph.addEdge(fromStation, toStation, distance, lineName);
                }
            }
        } catch (Exception e) {
            System.out.println("Error loading CSV: " + e.getMessage());
        }
    }
}
