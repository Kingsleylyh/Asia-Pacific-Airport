/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ccp;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class ATC implements Runnable {

    private static class Msg {
        final String text;
        final SynchronousQueue<Boolean> ack;
        Msg(String text, SynchronousQueue<Boolean> ack) {
            this.text = text; this.ack = ack;
        }
    }
    private static final Msg POISON = new Msg(null, null);
    private final BlockingQueue<Msg> printQueue = new LinkedBlockingQueue<>();
    private final ReentrantLock stateLock = new ReentrantLock(true);
    private final Condition canLand = stateLock.newCondition();
    private final Condition canTakeoff = stateLock.newCondition();
    private int groundCount = 0;
    private boolean emergencyPending = false;
    private Runway runway;
    private Gate gate;
    private Thread atcThread;

    public void init(Runway runway, Gate gate) {
        this.runway = runway;
        this.gate = gate;
    }

    public void startATCThread() {
        atcThread = new Thread(this, "Thread-ATC");
        atcThread.setDaemon(false);
        atcThread.start();
    }

    public void stopATCThread() throws InterruptedException {
        printQueue.put(POISON);
        atcThread.join();
    }

    @Override
    public void run() {
        while (true) {
            try {
                Msg m = printQueue.take();
                if (m == POISON) break;
                java.lang.System.out.println("[Thread-ATC] ATC: " + m.text);
                if (m.ack != null) m.ack.put(Boolean.TRUE);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    private void atcSay(String text) {
        try { printQueue.put(new Msg(text, null)); }
        catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }

    private void atcSaySync(String text) throws InterruptedException {
        SynchronousQueue<Boolean> ack = new SynchronousQueue<>();
        printQueue.put(new Msg(text, ack));
        ack.take();
    }

    public void requestLandingPermission(Plane plane) throws InterruptedException {
        stateLock.lockInterruptibly();
        try {
            if (plane.isEmergency()) {
                atcSay("EMERGENCY declared by " + plane.getName() + ". Fuel shortage.");
                emergencyPending = true;
            }

            while (true) {
                boolean runwayFree = !runway.isOccupied();
                boolean slotFree = groundCount < System.MAX_PLANES_ON_GROUND;
                boolean emergencyOk = !emergencyPending || plane.isEmergency();
                boolean gateReady = gate.hasAvailable();

                if (!emergencyOk) {
                    atcSay("Landing permission denied for " + plane.getName() + ". Emergency aircraft has priority.");
                    atcSay(plane.getName() + " waiting in air.");
                    canLand.await();
                    continue;
                }
                if (!slotFree) {
                    atcSay("Landing permission denied for " + plane.getName() + ". Airport full.");
                    atcSay(plane.getName() + " waiting in air.");
                    canLand.await();
                    continue;
                }
                if (!runwayFree) {
                    atcSay("Landing permission denied for " + plane.getName() + ". Runway occupied.");
                    atcSay(plane.getName() + " waiting in air.");
                    canLand.await();
                    continue;
                }
                if (!gateReady) {
                    atcSay("Landing permission denied for " + plane.getName() + ". No gate available.");
                    atcSay(plane.getName() + " waiting in air.");
                    canLand.await();
                    continue;
                }

                int reservedGate = gate.pollGate();
                plane.setReservedGate(reservedGate);
                runway.acquire();         
                atcSaySync("Landing permission granted for " + plane.getName() + ".");
                atcSaySync(plane.getName() + " is using runway.");
                return;
            }
        } finally {
            stateLock.unlock();
        }
    }

    public void notifyLandedAndAssignGate(Plane plane) throws InterruptedException {
        stateLock.lock();
        try {
            groundCount++;
            atcSaySync(plane.getName() + " landed. Runway cleared. Ground count = " + groundCount + ".");
            if (plane.isEmergency()) {
                emergencyPending = false;
                atcSay("Emergency " + plane.getName() + " cleared for landing!");
            }
            atcSaySync(plane.getName() + " assigned Gate-" + plane.getReservedGate() + ".");
            canLand.signalAll();
            canTakeoff.signalAll();
        } finally {
            stateLock.unlock();
        }
    }

    public void requestTakeoffPermission(Plane plane) throws InterruptedException {
        stateLock.lockInterruptibly();
        try {
            while (runway.isOccupied()) {
                canTakeoff.await();
            }
            runway.acquire();
            atcSaySync("Takeoff permission granted for " + plane.getName() + ". Runway is free.");
            atcSaySync(plane.getName() + " is using runway for takeoff.");
        } finally {
            stateLock.unlock();
        }
    }

    public void notifyTookOff(Plane plane) {
        stateLock.lock();
        try {
            groundCount--;
            atcSay(plane.getName() + " took off. Runway cleared. Ground count = " + groundCount + ".");
            canLand.signalAll();
            canTakeoff.signalAll();
        } finally {
            stateLock.unlock();
        }
    }

    public int getGroundCount() {
        stateLock.lock();
        try { return groundCount; }
        finally { stateLock.unlock(); }
    }
}