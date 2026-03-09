/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ccp;

public class Cleaning implements Runnable {

    private final String planeName;

    public Cleaning(String planeName) {
        this.planeName = planeName;
    }

    @Override
    public void run() {
        try {
            java.lang.System.out.println("[" + Thread.currentThread().getName() + "] Cleaning: Cleaning " + planeName);
            Thread.sleep(System.CLEANING_DURATION_MS);
            java.lang.System.out.println("[" + Thread.currentThread().getName() + "] Cleaning: Finished Cleaning " + planeName);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}