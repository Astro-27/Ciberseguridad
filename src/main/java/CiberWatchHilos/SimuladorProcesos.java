/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package CiberWatchHilos;

import cyberwatcModel.Proceso;
import cyberwatchUtils.LoggerServicio;
import java.util.Random;


/**
 *
 * @author brian
 */


public class SimuladorProcesos extends Thread {
    private String[] listaNegra = {"keylogger.exe", "trojan.exe", "miner.exe"};
    private Random random = new Random();

    @Override
    public void run() {
        System.out.println("[SISTEMA] Monitor de Procesos activado.");
        
        while (true) {
            try {
                // 1. Simular la creación de un proceso aleatorio
                Proceso p = generarProcesoAleatorio();
                
                // 2. Analizar si el proceso es peligroso
                analizarProceso(p);
                
                
                Thread.sleep(4000); // Analiza un proceso nuevo cada 4 segundos
            } catch (InterruptedException e) {
                break;
            }
        }
    }

    private Proceso generarProcesoAleatorio() {
        String[] nombres = {"chrome.exe", "word.exe", "keylogger.exe", "svchost.exe", "miner.exe", "spotify.exe"};
        String nombre = nombres[random.nextInt(nombres.length)];
        int pid = random.nextInt(9000) + 1000;
        double cpu = random.nextDouble() * 100; // Uso de CPU de 0 a 100%
        
        return new Proceso(nombre, pid, cpu);
    }

    private void analizarProceso(Proceso p) {
        // Regla 1: Revisar Lista Negra
        for (String prohibido : listaNegra) {
            if (p.getNombre().equalsIgnoreCase(prohibido)) {
                LoggerServicio.registrarAlerta("PROCESOS", "¡ALERTA DE SEGURIDAD! Proceso prohibido detectado: " + p.getNombre() + " (PID: " + p.getPid() + ")");
            }
        }

        // Regla 2: Revisar uso excesivo de CPU (Umbral del 80%)
        if (p.getUsoCPU() > 80.0) {
            LoggerServicio.registrarAlerta("PROCESOS", "Uso excesivo de CPU: " + p.getNombre() + " consumiendo " + String.format("%.2f", p.getUsoCPU()) + "%");
        }
    }
}