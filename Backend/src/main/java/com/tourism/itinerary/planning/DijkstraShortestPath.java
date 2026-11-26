package com.tourism.itinerary.planning;

import java.util.*;

public class DijkstraShortestPath {
    public static class Result {
        public final List<UUID> path;
        public final double totalCost;
        public Result(List<UUID> path, double totalCost) { this.path = path; this.totalCost = totalCost; }
    }

    public Result shortestPath(TravelGraph graph, UUID source, UUID target, boolean useDistance) {
        if (source.equals(target)) return new Result(List.of(source), 0.0);
        Map<UUID, Double> dist = new HashMap<>();
        Map<UUID, UUID> prev = new HashMap<>();
        PriorityQueue<UUID> pq = new PriorityQueue<>(Comparator.comparingDouble(d -> dist.getOrDefault(d, Double.POSITIVE_INFINITY)));
        for (UUID v : graph.getVertices()) dist.put(v, Double.POSITIVE_INFINITY);
        dist.put(source, 0.0);
        pq.add(source);
        Set<UUID> visited = new HashSet<>();
        while (!pq.isEmpty()) {
            UUID u = pq.poll();
            if (!visited.add(u)) continue;
            if (u.equals(target)) break;
            for (TravelEdge e : graph.getEdgesFrom(u)) {
                UUID v = e.getToDestinationId();
                double w = useDistance ? e.getTravelDistanceKm() : e.getTravelTimeMinutes();
                if (w < 0 || !Double.isFinite(w)) throw new IllegalArgumentException("invalid weight");
                double alt = dist.get(u) + w;
                if (alt < dist.getOrDefault(v, Double.POSITIVE_INFINITY)) {
                    dist.put(v, alt);
                    prev.put(v, u);
                    pq.add(v);
                }
            }
        }
        if (!dist.containsKey(target) || dist.get(target) == Double.POSITIVE_INFINITY) {
            return new Result(Collections.emptyList(), Double.POSITIVE_INFINITY);
        }
        List<UUID> path = new ArrayList<>();
        for (UUID at = target; at != null; at = prev.get(at)) {
            path.add(at);
            if (at.equals(source)) break;
        }
        Collections.reverse(path);
        return new Result(path, dist.get(target));
    }
}
