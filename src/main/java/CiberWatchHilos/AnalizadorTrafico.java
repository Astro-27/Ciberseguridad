/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package CiberWatchHilos;
import cyberwatchUtils.LoggerServicio;
import java.io.*;
import java.util.*;
/**
 *
 * @author brian
 */

 

public class AnalizadorTrafico extends Thread {
    private String rutaLog = "traffic.log";
    private Map<String, Integer> contadorIPs = new HashMap<>();
    private List<String> puertosPeligrosos = Arrays.asList("4444", "666", "8080");

    @Override
    public void run() {
        System.out.println("[SISTEMA] Analizador de Tráfico activado.");
        
        while (true) {
            try (BufferedReader br = new BufferedReader(new FileReader(rutaLog))) {
                String linea;
                while ((linea = br.readLine()) != null) {
                    // Formato esperado: [IP] [PUERTO]
                    // Ejemplo: 192.168.1.50 4444
                    analizarLinea(linea);
                }
                
                // Limpiar el contador cada cierto tiempo para simular tiempo real
                contadorIPs.clear(); 
                
                Thread.sleep(7000); // Revisa cada 7 segundos
            } catch (IOException | InterruptedException e) {
                // Si el archivo no existe aún, esperamos
                try { Thread.sleep(2000); } catch (InterruptedException ex) {}
            }
        }
    }

    private void analizarLinea(String linea) {
        String[] partes = linea.split(" ");
        if (partes.length >= 2) {
            String ip = partes[0];
            String puerto = partes[1];

            // 1. Detectar puertos prohibidos
            if (puertosPeligrosos.contains(puerto)) {
                LoggerServicio.registrarAlerta("RED", "Conexión sospechosa al puerto " + puerto + " desde " + ip);
            }

            // 2. Detectar IPs repetidas (Fuerza bruta / DoS)
            int intentos = contadorIPs.getOrDefault(ip, 0) + 1;
            contadorIPs.put(ip, intentos);
            
            if (intentos > 5) {
                LoggerServicio.registrarAlerta("RED", "Actividad anómala: Múltiples conexiones desde " + ip);
            }
        }
    }
}