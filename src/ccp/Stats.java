/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ccp;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class Stats {

    private final AtomicInteger planesServed = new AtomicInteger(0);
    private final AtomicInteger totalPassengers = new AtomicInteger(0);
    private final AtomicLong totalWait = new AtomicLong(0);
    private final AtomicLong maxWait = new AtomicLong(Long.MIN_VALUE);
    private final AtomicLong minWait = new AtomicLong(Long.MAX_VALUE);
    private final AtomicInteger waitSamples = new AtomicInteger(0);

    public void recordWaitTime(long ms) {
        totalWait.addAndGet(ms);
        waitSamples.incrementAndGet();
        long cur;
        do { cur = maxWait.get(); } 
        while (ms > cur && !maxWait.compareAndSet(cur, ms));
        do { cur = minWait.get(); }
        while (ms < cur && !minWait.compareAndSet(cur, ms));
    }

    public void addPassengersBoarded(int n){ 
        totalPassengers.addAndGet(n);
    }
    public void planeServed(){ 
        planesServed.incrementAndGet();
    }

    public int  getPlanesServed(){
        return planesServed.get(); 
    }
    public int  getTotalPassengers(){
        return totalPassengers.get(); 
    }
    public long getMaxWaitTime(){ 
        return maxWait.get() == Long.MIN_VALUE ? 0 : maxWait.get(); 
    }
    public long getMinWaitTime(){ 
        return minWait.get() == Long.MAX_VALUE ? 0 : minWait.get(); 
    }
    public long getAvgWaitTime(){
        int s = waitSamples.get();
        return s == 0 ? 0 : totalWait.get() / s;
    }
}