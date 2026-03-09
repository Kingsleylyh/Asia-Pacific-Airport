/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ccp;

import java.util.concurrent.Semaphore;

public class RefuelTruck {

    private final Semaphore semaphore = new Semaphore(1, true);

    public void startRefuel(String planeName) throws InterruptedException {
        semaphore.acquire();
        java.lang.System.out.println("[" + Thread.currentThread().getName() + "] RefuelTruck: Refuelling " + planeName);
    }

    public void finishRefuel(String planeName) {
        java.lang.System.out.println("[" + Thread.currentThread().getName() + "] RefuelTruck: Finished refuelling " + planeName);
        semaphore.release();
    }
}