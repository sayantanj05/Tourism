package com.tourism.itinerary.planning;

import com.tourism.entity.Destination;
import org.locationtech.jts.geom.Point;

import java.util.*;

public class TravelGraphBuilder {
    public static class BuildResult {
        public final TravelGraph graph;
        public final List<String> warnings;
        public BuildResult(TravelGraph graph, List<String> warnings) { this.graph = graph; this.warnings = warnings; }
    }

    public BuildResult build(List<Destination> candidates) {
        TravelGraph g = new TravelGraph();
        List<String> warnings = new ArrayList<>();
        List<Destination> valid = new ArrayList<>();
        for (Destination d : candidates) {
            if (d.getGeoLocation() == null) {
                warnings.add("Destination " + d.getId() + " excluded: missing coordinates");
                continue;
            }
            g.addVertex(d.getId());
            valid.add(d);
        }
        for (int i = 0; i < valid.size(); i++) {
            for (int j = 0; j < valid.size(); j++) {
                if (i == j) continue;
                Destination a = valid.get(i), b = valid.get(j);
                double dist = haversineKm(a.getGeoLocation(), b.getGeoLocation());
                if (!Double.isFinite(dist) || dist < 0) {
                    warnings.add("Non-finite distance between " + a.getId() + " and " + b.getId());
                    continue;
                }
                g.addEdge(new TravelEdge(a.getId(), b.getId(), dist, dist));
            }
        }
        return new BuildResult(g, warnings);
    }

    private double haversineKm(Point p1, Point p2) {
        double R = 6371.0;
        double dLat = Math.toRadians(p2.getY() - p1.getY());
        double dLon = Math.toRadians(p2.getX() - p1.getX());
        double a = Math.sin(dLat/2)*Math.sin(dLat/2) + Math.cos(Math.toRadians(p1.getY()))*Math.cos(Math.toRadians(p2.getY()))*Math.sin(dLon/2)*Math.sin(dLon/2);
        return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1-a));
    }
}
