package com.example.ca2jamestreacysamitaire;

import java.util.*;

public class RoutingBenchmark {
    private Graph graph;
    private String startStation;
    private String endStation;
    private Set<String> stationsToAvoid;
    private List<String> waypoints;

    public void setup() {
        graph = new Graph();
        CSVLoader.loadGraphFromCSV(graph, "stations.csv");

        startStation = "Leopoldau";
        endStation = "Oberlaa";

        stationsToAvoid = new HashSet<>();

        waypoints = new ArrayList<>();
    }

    public void runAllBenchmarks() {
        setup();

        System.out.println("Running benchmarks on Vienna U-Bahn network");
        System.out.println("Start station: " + startStation);
        System.out.println("End station: " + endStation);
        System.out.println("---------------------------------------------");

        int runs = 5;

        long bfsTotal = 0;
        for (int i = 0; i < runs; i++) {
            bfsTotal += benchmarkBFS();
        }
        double bfsAvg = bfsTotal / (double) runs / 1_000_000.0;

        long dfsTotal = 0;
        for (int i = 0; i < runs; i++) {
            dfsTotal += benchmarkDFS();
        }
        double dfsAvg = dfsTotal / (double) runs / 1_000_000.0;

        long dijkstraTotal = 0;
        for (int i = 0; i < runs; i++) {
            dijkstraTotal += benchmarkDijkstra();
        }
        double dijkstraAvg = dijkstraTotal / (double) runs / 1_000_000.0;

        long dijkstraPenaltyTotal = 0;
        for (int i = 0; i < runs; i++) {
            dijkstraPenaltyTotal += benchmarkDijkstraWithPenalty();
        }
        double dijkstraPenaltyAvg = dijkstraPenaltyTotal / (double) runs / 1_000_000.0;

        System.out.println("Algorithm\t\tAverage Time (ms)");
        System.out.println("---------------------------------------------");
        System.out.printf("BFS\t\t\t%.2f\n", bfsAvg);
        System.out.printf("DFS\t\t\t%.2f\n", dfsAvg);
        System.out.printf("Dijkstra\t\t%.2f\n", dijkstraAvg);
        System.out.printf("Dijkstra+Penalty\t%.2f\n", dijkstraPenaltyAvg);
    }

    public long benchmarkBFS() {
        long startTime = System.nanoTime();
        BFS.findShortestRoute(graph, startStation, endStation);
        long endTime = System.nanoTime();
        return endTime - startTime;
    }

    public long benchmarkDFS() {
        long startTime = System.nanoTime();
        DFS.findAllRoutes(graph, startStation, endStation);
        long endTime = System.nanoTime();
        return endTime - startTime;
    }

    public long benchmarkDijkstra() {
        long startTime = System.nanoTime();
        Dijkstra.findShortestPath(graph, startStation, endStation);
        long endTime = System.nanoTime();
        return endTime - startTime;
    }

    public long benchmarkDijkstraWithPenalty() {
        long startTime = System.nanoTime();
        DijkstraWithPenalty.findPath(graph, startStation, endStation, 1.0);
        long endTime = System.nanoTime();
        return endTime - startTime;
    }

    public static void main(String[] args) {
        RoutingBenchmark benchmark = new RoutingBenchmark();
        benchmark.runAllBenchmarks();
    }
}
