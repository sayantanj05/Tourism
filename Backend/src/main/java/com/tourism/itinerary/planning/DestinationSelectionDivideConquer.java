package com.tourism.itinerary.planning;

import java.util.*;

public class DestinationSelectionDivideConquer {
    public static class Item {
        public final UUID id; public final double value; public final int durationMinutes;
        public Item(UUID id, double value, int durationMinutes){this.id=id;this.value=value;this.durationMinutes=durationMinutes;}
    }
    public static class Result {
        public final List<UUID> selectedIds; public final double totalValue; public final int totalDuration;
        public Result(List<UUID> ids,double v,int d){selectedIds=ids;totalValue=v;totalDuration=d;}
    }
    private static final int MAX_CAPACITY=10000;

    public Result select(List<Item> items,int capacity){
        if(capacity<0) throw new IllegalArgumentException("capacity must be >=0");
        if(capacity>MAX_CAPACITY) throw new IllegalArgumentException("capacity exceeds bound");
        List<Item> valid=new ArrayList<>();
        for(Item it:items) if(it.durationMinutes>=0) valid.add(it);
        if(valid.isEmpty() || capacity==0) return new Result(new ArrayList<>(),0.0,0);
        double[] table=computeTable(valid,0,valid.size()-1,capacity);
        double optimal=table[capacity];
        List<UUID> selected=reconstruct(valid,0,valid.size()-1,capacity,optimal);
        int dur=0; for(UUID id:selected) for(Item it:valid) if(it.id.equals(id)) dur+=it.durationMinutes;
        return new Result(selected,optimal,dur);
    }

    private double[] computeTable(List<Item> items,int lo,int hi,int cap){
        if(lo>hi) return new double[cap+1];
        if(lo==hi){
            double[] t=new double[cap+1];
            Item it=items.get(lo);
            if(it.durationMinutes<=cap){
                for(int c=it.durationMinutes;c<=cap;c++) t[c]=it.value;
            }
            return t;
        }
        int mid=(lo+hi)/2;
        double[] left=computeTable(items,lo,mid,cap);
        double[] right=computeTable(items,mid+1,hi,cap);
        double[] merged=new double[cap+1];
        for(int t=0;t<=cap;t++){
            double best=0;
            for(int k=0;k<=t;k++) best=Math.max(best,left[k]+right[t-k]);
            merged[t]=best;
        }
        return merged;
    }

    private List<UUID> reconstruct(List<Item> items,int lo,int hi,int cap,double optimal){
        List<UUID> res=new ArrayList<>();
        if(lo>hi || cap<=0) return res;
        if(lo==hi){
            Item it=items.get(lo);
            if(it.durationMinutes<=cap && it.value>0 && optimal>=it.value-1e-9) res.add(it.id);
            return res;
        }
        int mid=(lo+hi)/2;
        double[] left=computeTable(items,lo,mid,cap);
        double[] right=computeTable(items,mid+1,hi,cap);
        // find split
        for(int k=0;k<=cap;k++){
            if(Math.abs(left[k]+right[cap-k]-optimal)<1e-9){
                res.addAll(reconstruct(items,lo,mid,k,left[k]));
                res.addAll(reconstruct(items,mid+1,hi,cap-k,right[cap-k]));
                return res;
            }
        }
        return res;
    }
}
