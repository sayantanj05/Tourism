package com.tourism.itinerary.planning;

import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class DestinationSelectionDivideConquerTest {
    @Test
    void selectsHighestValueFeasible() {
        UUID a=UUID.randomUUID(), b=UUID.randomUUID();
        var items=List.of(new DestinationSelectionDivideConquer.Item(a,10,5), new DestinationSelectionDivideConquer.Item(b,6,3));
        var r=new DestinationSelectionDivideConquer().select(items,5);
        assertEquals(10.0, r.totalValue);
    }
    @Test
    void matchesDP() {
        UUID a=UUID.randomUUID(), b=UUID.randomUUID(), c=UUID.randomUUID();
        var items=List.of(new DestinationSelectionDivideConquer.Item(a,10,5), new DestinationSelectionDivideConquer.Item(b,6,3), new DestinationSelectionDivideConquer.Item(c,4,2));
        var dc=new DestinationSelectionDivideConquer().select(items,5);
        var dpItems=List.of(new DestinationSelectionDP.Item(a,10,5), new DestinationSelectionDP.Item(b,6,3), new DestinationSelectionDP.Item(c,4,2));
        var dp=new DestinationSelectionDP().select(dpItems,5);
        assertEquals(dp.totalValue, dc.totalValue, 1e-9);
    }
    @Test
    void empty() {
        var r=new DestinationSelectionDivideConquer().select(List.of(),5);
        assertTrue(r.selectedIds.isEmpty());
    }
    @Test
    void zeroCapacity() {
        UUID a=UUID.randomUUID();
        var r=new DestinationSelectionDivideConquer().select(List.of(new DestinationSelectionDivideConquer.Item(a,10,1)),0);
        assertTrue(r.selectedIds.isEmpty());
    }
    @Test
    void largeCapacityRejected() {
        assertThrows(IllegalArgumentException.class, () -> new DestinationSelectionDivideConquer().select(List.of(), 100000));
    }
    @Test
    void invalidDurationSkipped() {
        UUID a=UUID.randomUUID();
        var r=new DestinationSelectionDivideConquer().select(List.of(new DestinationSelectionDivideConquer.Item(a,10,-1)),5);
        assertTrue(r.selectedIds.isEmpty());
    }
}
