package com.tourism.itinerary.planning;

import java.util.*;

public class DestinationSelectionDP {
    public static class Item {
        public final UUID id;
        public final double value;
        public final int durationMinutes;
        public Item(UUID id, double value, int durationMinutes) { this.id=id; this.value=value; this.durationMinutes=durationMinutes; }
    }
    public static class Result {
        public final List<UUID> selectedIds;
        public final double totalValue;
        public final int totalDuration;
        public Result(List<UUID> selectedIds, double totalValue, int totalDuration) { this.selectedIds=selectedIds; this.totalValue=totalValue; this.totalDuration=totalDuration; }
    }

    private static final int MAX_CAPACITY = 10000;

    public Result select(List<Item> items, int capacityMinutes) {
        if (capacityMinutes < 0) throw new IllegalArgumentException("capacity must be >= 0");
        if (capacityMinutes > MAX_CAPACITY) throw new IllegalArgumentException("capacity exceeds bound " + MAX_CAPACITY);
        List<Item> valid = new ArrayList<>();
        for (Item it : items) {
            if (it.durationMinutes < 0) continue; // invalid duration skipped
            valid.add(it);
        }
        int n = valid.size();
        double[][] dp = new double[n+1][capacityMinutes+1];
        for (int i=0;i<=n;i++) Arrays.fill(dp[i], 0.0);
        for (int i=1;i<=n;i++) {
            Item it = valid.get(i-1);
            int d = it.durationMinutes;
            for (int t=0;t<=capacityMinutes;t++) {
                dp[i][t] = dp[i-1][t];
                if (d <= t && d >= 0) {
                    double cand = dp[i-1][t-d] + it.value;
                    if (cand > dp[i][t]) dp[i][t] = cand; // tie-break by earlier? deterministic by input order
                }
            }
        }
        // reconstruct
        List<UUID> selected = new ArrayList<>();
        int t = capacityMinutes;
        for (int i=n;i>0;i--) {
            Item it = valid.get(i-1);
            int d = it.durationMinutes;
            if (d <= t && dp[i][t] > dp[i-1][t] + 1e-12) {
                selected.add(it.id);
                t -= d;
            }
        }
        Collections.reverse(selected);
        double totalValue = dp[n][capacityMinutes];
        int totalDur = 0;
        for (UUID id : selected) for (Item it: valid) if (it.id.equals(id)) totalDur += it.durationMinutes;
        return new Result(selected, totalValue, totalDur);
    }
}
