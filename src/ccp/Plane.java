/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ccp;

import java.util.Random;

public class Plane implements Runnable {

    private final int id;
    private final String name;
    private final boolean emergency;
    private final int passengers;
    private final ATC atc;
    private final Runway runway;
    private final Gate gate;
    private final RefuelTruck refuelTruck;
    private final Stats stats;
    private volatile int reservedGate = -1;

    public void setReservedGate(int g){ 
        this.reservedGate = g;
    }
    public int  getReservedGate(){ 
        return reservedGate;
    }

    public Plane(int id, ATC atc, Runway runway, Gate gate, RefuelTruck refuelTruck, Stats stats) {
        this.id = id;
        this.name = "Plane-" + id;
        this.emergency = (id == System.EMERGENCY_PLANE_ID);
        this.passengers = new Random().nextInt(System.MAX_PASSENGERS) + 1;
        this.atc = atc;
        this.runway = runway;
        this.gate = gate;
        this.refuelTruck = refuelTruck;
        this.stats = stats;
    }

    private void say(String msg) {
        java.lang.System.out.println("[" + Thread.currentThread().getName() + "] " + name + ": " + msg);
    }

    @Override
    public void run() {
        try {
            long waitStart = java.lang.System.currentTimeMillis();
            say("Requesting landing.");
            atc.requestLandingPermission(this);
            stats.recordWaitTime(java.lang.System.currentTimeMillis() - waitStart);
            
            say("Landing...");
            Thread.sleep(System.LANDING_DURATION_MS);
            
            say("Landed.");
            runway.release();
            atc.notifyLandedAndAssignGate(this);
            
            say("Coasting to Gate-" + reservedGate + ".");
            Thread.sleep(System.COAST_TO_GATE_MS);

            say("Docked at Gate-" + reservedGate + ".");

            Thread refuelThread = new Thread(() -> {
                try {
                    refuelTruck.startRefuel(name);
                    Thread.sleep(System.REFUEL_DURATION_MS);
                    refuelTruck.finishRefuel(name);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }, "Thread-Refuel-" + name);
            refuelThread.start();

            say("Passengers disembarking: " + passengers);
            Thread.sleep(System.DISEMBARK_DURATION_MS);
            say("Passengers disembarked.");

            Thread cleanThread = new Thread(new Cleaning(name), "Thread-Cleaning-" + name);
            cleanThread.start();
            cleanThread.join();
            refuelThread.join();

            say("Passengers boarding: " + passengers);
            Thread.sleep(System.EMBARK_DURATION_MS);
            say("Passengers boarded.");
            stats.addPassengersBoarded(passengers);

            say("Requesting takeoff.");
            atc.requestTakeoffPermission(this);

            say("Taking off...");
            Thread.sleep(System.TAKEOFF_DURATION_MS);
            say("Took off.");
            runway.release();
            gate.releaseGate(reservedGate);
            atc.notifyTookOff(this);
            
            stats.planeServed();

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            java.lang.System.err.println(name + " was interrupted!");
        }
    }

    public String getName(){ 
        return name; 
    }
    public int getId(){ 
        return id; 
    }
    public boolean isEmergency(){ 
        return emergency; 
    }
    public int getPassengers(){ 
        return passengers; 
    }
}