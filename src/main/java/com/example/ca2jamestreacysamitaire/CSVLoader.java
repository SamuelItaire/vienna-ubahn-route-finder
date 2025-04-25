package com.example.ca2jamestreacysamitaire;

import java.util.Scanner;

class CSVLoader {
    public static void loadGraphFromCSV(Graph graph, String path) {
        try (Scanner scanner = new Scanner(new java.io.File(path))) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                if (line.isBlank() || line.startsWith("#")) continue;
                String[] parts = line.split(",");
                if (parts.length == 7) {
                    String from = parts[0].trim();
                    double lat1 = Double.parseDouble(parts[1]);
                    double lon1 = Double.parseDouble(parts[2]);
                    String to = parts[3].trim();
                    double lat2 = Double.parseDouble(parts[4]);
                    double lon2 = Double.parseDouble(parts[5]);
                    String lineName = parts[6].trim();

                    graph.addStation(from, lat1, lon1);
                    graph.addStation(to, lat2, lon2);
                    double dist = Math.sqrt(Math.pow(lat1 - lat2, 2) + Math.pow(lon1 - lon2, 2));
                    graph.addEdge(from, to, dist, lineName);
                }
            }
        } catch (Exception e) {
            System.out.println("Error loading CSV: " + e.getMessage());
        }
    }
}