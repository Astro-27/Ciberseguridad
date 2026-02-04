/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cyberwatcModel;

/**
 *
 * @author brian
 */
public class Proceso {
    private String nombre;
    private int pid;
    private double usoCPU;

    public Proceso(String nombre, int pid, double usoCPU) {
        this.nombre = nombre;
        this.pid = pid;
        this.usoCPU = usoCPU;
    }

    // Getters para que el monitor pueda leer los datos
    public String getNombre() { return nombre; }
    public int getPid() { return pid; }
    public double getUsoCPU() { return usoCPU; }

    @Override
    public String toString() {
        return "Proceso: " + nombre + " (PID: " + pid + ") - CPU: " + usoCPU + "%";
    }
}