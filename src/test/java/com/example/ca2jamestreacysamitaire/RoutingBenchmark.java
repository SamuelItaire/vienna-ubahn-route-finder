package com.example.ca2jamestreacysamitaire;

import java.util.*;

/**
 * A simple benchmarking class for routing algorithms.
 * This class measures the execution time of different routing algorithms
 * on the Vienna U-Bahn network.
 */
public class RoutingBenchmark {
    private Graph graph;
    private String startStation;
    private String endStation;
    private Set<String> stationsToAvoid;
    private List<String> waypoints;
    
    /**
     * Initialize the benchmark with the Vienna U-Bahn network.
     */
    public void setup() {
        // Load the Vienna U-Bahn network
        graph = new Graph();
        CSVLoader.loadGraphFromCSV(graph, "stations.csv");
        
        // Choose start and end stations that are far apart
        startStation = "Leopoldau";  // U1 line start
        endStation = "Oberlaa";      // U1 line end
        
        // Stations to avoid (empty for benchmarking)
        stationsToAvoid = new HashSet<>();
        
        // Waypoints (empty for basic benchmarking)
        waypoints = new ArrayList<>();
    }
    
    /**
     * Run all benchmarks and print the results.
     */
    public void runAllBenchmarks() {
        setup();
        
        System.out.println("Running benchmarks on Vienna U-Bahn network");
        System.out.println("Start station: " + startStation);
        System.out.println("End station: " + endStation);
        System.out.println("---------------------------------------------");
        
        // Run each benchmark multiple times and take the average
        int runs = 5;
        
        // BFS benchmark
        long bfsTotal = 0;
        for (int i = 0; i < runs; i++) {
            bfsTotal += benchmarkBFS();
        }
        double bfsAvg = bfsTotal / (double) runs / 1_000_000.0; // Convert to milliseconds
        
        // DFS benchmark
        long dfsTotal = 0;
        for (int i = 0; i < runs; i++) {
            dfsTotal += benchmarkDFS();
        }
        double dfsAvg = dfsTotal / (double) runs / 1_000_000.0; // Convert to milliseconds
        
        // Dijkstra benchmark
        long dijkstraTotal = 0;
        for (int i = 0; i < runs; i++) {
            dijkstraTotal += benchmarkDijkstra();
        }
        double dijkstraAvg = dijkstraTotal / (double) runs / 1_000_000.0; // Convert to milliseconds
        
        // Dijkstra with penalty benchmark
        long dijkstraPenaltyTotal = 0;
        for (int i = 0; i < runs; i++) {
            dijkstraPenaltyTotal += benchmarkDijkstraWithPenalty();
        }
        double dijkstraPenaltyAvg = dijkstraPenaltyTotal / (double) runs / 1_000_000.0; // Convert to milliseconds
        
        // Print results
        System.out.println("Algorithm\t\tAverage Time (ms)");
        System.out.println("---------------------------------------------");
        System.out.printf("BFS\t\t\t%.2f\n", bfsAvg);
        System.out.printf("DFS\t\t\t%.2f\n", dfsAvg);
        System.out.printf("Dijkstra\t\t%.2f\n", dijkstraAvg);
        System.out.printf("Dijkstra+Penalty\t%.2f\n", dijkstraPenaltyAvg);
    }
    
    /**
     * Benchmark the BFS algorithm.
     * @return Execution time in nanoseconds
     */
    public long benchmarkBFS() {
        long startTime = System.nanoTime();
        BFS.findShortestRoute(graph, startStation, endStation);
        long endTime = System.nanoTime();
        return endTime - startTime;
    }
    
    /**
     * Benchmark the DFS algorithm.
     * @return Execution time in nanoseconds
     */
    public long benchmarkDFS() {
        long startTime = System.nanoTime();
        DFS.findAllRoutes(graph, startStation, endStation);
        long endTime = System.nanoTime();
        return endTime - startTime;
    }
    
    /**
     * Benchmark the Dijkstra algorithm.
     * @return Execution time in nanoseconds
     */
    public long benchmarkDijkstra() {
        long startTime = System.nanoTime();
        Dijkstra.findShortestPath(graph, startStation, endStation);
        long endTime = System.nanoTime();
        return endTime - startTime;
    }
    
    /**
     * Benchmark the Dijkstra with penalty algorithm.
     * @return Execution time in nanoseconds
     */
    public long benchmarkDijkstraWithPenalty() {
        long startTime = System.nanoTime();
        DijkstraWithPenalty.findPath(graph, startStation, endStation, 1.0);
        long endTime = System.nanoTime();
        return endTime - startTime;
    }
    
    /**
     * Main method to run the benchmarks.
     */
    public static void main(String[] args) {
        RoutingBenchmark benchmark = new RoutingBenchmark();
        benchmark.runAllBenchmarks();
    }
}