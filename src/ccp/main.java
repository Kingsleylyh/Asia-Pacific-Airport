/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package ccp;

public class main {
    public static void main(String[] args) {
        ATCManager manager = new ATCManager();
        try {
            manager.run();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            java.lang.System.err.println("Interruption Error: " + e.getMessage());
        }
    }
}