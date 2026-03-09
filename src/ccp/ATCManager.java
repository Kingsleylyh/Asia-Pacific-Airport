/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ccp;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ATCManager {

    private final ATC atc;
    private final Runway runway;
    private final Gate gate;
    private final RefuelTruck refuelTruck;
    private final Stats stats;
    private final Random rand = new Random();

    public ATCManager() {
        runway = new Runway();
        gate = new Gate(System.NUM_GATES);
        atc = new ATC();
        atc.init(runway, gate); 
        refuelTruck = new RefuelTruck();
        stats = new Stats();
    }

    public void run() throws InterruptedException {
        java.lang.System.out.println("run:");
        atc.startATCThread();

        List<Thread> threads = new ArrayList<>();
        for (int i = 1; i <= System.TOTAL_PLANES; i++) {
            Plane p = new Plane(i, atc, runway, gate, refuelTruck, stats);
            Thread t = new Thread(p, "Thread-Plane-" + i);
            threads.add(t);
            t.start();
            Thread.sleep(rand.nextInt(System.ARRIVAL_MAX_DELAY_MS + 1));
        }

        for (Thread t : threads) t.join();
        atc.stopATCThread();
        printReport();
    }

    private void printReport() {
        java.lang.System.out.println();
        java.lang.System.out.println("===== ASIA PACIFIC AIRPORT REPORT =====");
        java.lang.System.out.println("Sanity Check: " + (gate.allGatesEmpty()? "All gates are empty." : "WARNING – gates NOT empty!"));
        java.lang.System.out.println("Planes Served: " + stats.getPlanesServed());
        java.lang.System.out.println("Total Passengers Boarded: " + stats.getTotalPassengers());
        java.lang.System.out.println("Maximum Waiting Time: " + stats.getMaxWaitTime() + " ms");
        java.lang.System.out.println("Minimum Waiting Time: " + stats.getMinWaitTime() + " ms");
        java.lang.System.out.println("Average Waiting Time: " + stats.getAvgWaitTime() + " ms");
    }
}