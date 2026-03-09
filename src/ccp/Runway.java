/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ccp;

import java.util.concurrent.locks.ReentrantLock;

public class Runway {

    private final ReentrantLock lock = new ReentrantLock(true);

    public void acquire() throws InterruptedException {
        lock.lockInterruptibly();
    }

    public void release() {
        if (lock.isHeldByCurrentThread()) lock.unlock();
    }

    public boolean isOccupied() {
        return lock.isLocked();
    }
}