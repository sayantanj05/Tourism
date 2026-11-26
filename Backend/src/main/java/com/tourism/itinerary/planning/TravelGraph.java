package com.tourism.itinerary.planning;

import java.util.*;

public class TravelGraph {
    private final Map<UUID, List<TravelEdge>> adjacency = new HashMap<>();

    public void addVertex(UUID id) { adjacency.putIfAbsent(id, new ArrayList<>()); }
    public void addEdge(TravelEdge edge) {
        addVertex(edge.getFromDestinationId());
        addVertex(edge.getToDestinationId());
        adjacency.get(edge.getFromDestinationId()).add(edge);
    }
    public Set<UUID> getVertices() { return new HashSet<>(adjacency.keySet()); }
    public List<TravelEdge> getEdgesFrom(UUID id) { return new ArrayList<>(adjacency.getOrDefault(id, Collections.emptyList())); }
    public boolean contains(UUID id) { return adjacency.containsKey(id); }
}
