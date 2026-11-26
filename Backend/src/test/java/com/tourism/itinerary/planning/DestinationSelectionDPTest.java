package com.tourism.itinerary.planning;

import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class DestinationSelectionDPTest {
    @Test
    void selectsHighestValueFeasible() {
        UUID a=UUID.randomUUID(), b=UUID.randomUUID();
        var items=List.of(new DestinationSelectionDP.Item(a,10,5), new DestinationSelectionDP.Item(b,6,3));
        var r=new DestinationSelectionDP().select(items,5);
        assertEquals(List.of(a), r.selectedIds);
        assertEquals(10.0, r.totalValue);
    }
    @Test
    void exceedsCapacityNotSelected() {
        UUID a=UUID.randomUUID();
        var items=List.of(new DestinationSelectionDP.Item(a,10,10));
        var r=new DestinationSelectionDP().select(items,5);
        assertTrue(r.selectedIds.isEmpty());
    }
    @Test
    void atMostOnce() {
        UUID a=UUID.randomUUID();
        var items=List.of(new DestinationSelectionDP.Item(a,10,2));
        var r=new DestinationSelectionDP().select(items,4);
        assertEquals(1, Collections.frequency(r.selectedIds,a));
    }
    @Test
    void empty() {
        var r=new DestinationSelectionDP().select(List.of(),5);
        assertTrue(r.selectedIds.isEmpty());
    }
    @Test
    void zeroCapacity() {
        UUID a=UUID.randomUUID();
        var r=new DestinationSelectionDP().select(List.of(new DestinationSelectionDP.Item(a,10,1)),0);
        assertTrue(r.selectedIds.isEmpty());
    }
    @Test
    void invalidDurationSkipped() {
        UUID a=UUID.randomUUID();
        var r=new DestinationSelectionDP().select(List.of(new DestinationSelectionDP.Item(a,10,-1)),5);
        assertTrue(r.selectedIds.isEmpty());
    }
    @Test
    void largeCapacityRejected() {
        assertThrows(IllegalArgumentException.class, () -> new DestinationSelectionDP().select(List.of(), 100000));
    }
    @Test
    void reconstructionIds() {
        UUID a=UUID.randomUUID(), b=UUID.randomUUID();
        var items=List.of(new DestinationSelectionDP.Item(a,5,2), new DestinationSelectionDP.Item(b,5,2));
        var r=new DestinationSelectionDP().select(items,4);
        assertEquals(2, r.selectedIds.size());
    }
}
