/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ccp;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

public class Gate {

    private final BlockingQueue<Integer> available;
    private final int total;

    public Gate(int numGates) {
        this.total = numGates;
        available = new ArrayBlockingQueue<>(numGates);
        for (int i = 1; i <= numGates; i++) available.add(i);
    }

    public int pollGate() {
        Integer g = available.poll();
        return g != null ? g : -1;
    }

    public boolean hasAvailable() {
        return !available.isEmpty();
    }

    public void releaseGate(int gateNumber) {
        available.add(gateNumber);
    }

    public boolean allGatesEmpty() {
        return available.size() == total;
    }
}