/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package CiberWatchHilos;

import cyberwatchUtils.LoggerServicio;
import java.io.*;
import java.security.MessageDigest;
import java.util.*;

/**
 *
 * @author brian
 */
public class MonitorIntegridad extends Thread {

    private String rutaCarpeta;
    private Map<String, String> hashesArchivos;
    private boolean activo = true;

    public MonitorIntegridad(String ruta) {
        this.rutaCarpeta = ruta;
        this.hashesArchivos = new HashMap<>();
        // Escaneo inicial para conocer los archivos antes de empezar
        prepararInventario();
    }

    private void prepararInventario() {
        File carpeta = new File(rutaCarpeta);
        File[] archivos = carpeta.listFiles();
        if (archivos != null) {
            for (File f : archivos) {
                if (f.isFile()) {
                    hashesArchivos.put(f.getName(), calcularSHA256(f));
                }
            }
        }
    }

    // El motor del hash SHA-256
    private String calcularSHA256(File archivo) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            FileInputStream fis = new FileInputStream(archivo);
            byte[] buffer = new byte[1024];
            int leidos;
            while ((leidos = fis.read(buffer)) != -1) {
                digest.update(buffer, 0, leidos);
            }
            fis.close();

            // Convertir bytes a hexadecimal
            StringBuilder hexString = new StringBuilder();
            for (byte b : digest.digest()) {
                hexString.append(String.format("%02x", b));
            }
            return hexString.toString();
        } catch (Exception e) {
            return "error";
        }
    }
    
    @Override
    public void run() {
        System.out.println("[SISTEMA] Monitor de Integridad activado en: " + rutaCarpeta);

        while (activo) {
            try {
                File carpeta = new File(rutaCarpeta);
                File[] archivosActuales = carpeta.listFiles();
                Set<String> archivosEnDisco = new HashSet<>();

                if (archivosActuales != null) {
                    for (File f : archivosActuales) {
                        if (f.isFile()) {
                            String nombre = f.getName();
                            archivosEnDisco.add(nombre);
                            String hashActual = calcularSHA256(f);

                            // 1. Detectar archivos NUEVOS o MODIFICADOS
                            if (!hashesArchivos.containsKey(nombre)) {
                                LoggerServicio.registrarAlerta("INTEGRIDAD", "Archivo nuevo detectado: " + nombre);
                                hashesArchivos.put(nombre, hashActual);
                            } else if (!hashesArchivos.get(nombre).equals(hashActual)) {
                                LoggerServicio.registrarAlerta("INTEGRIDAD", "El archivo " + nombre + " ha sido modificado.");
                                hashesArchivos.put(nombre, hashActual);
                            }
                        }
                    }
                }

                // 2. Detectar archivos ELIMINADOS
                Iterator<String> it = hashesArchivos.keySet().iterator();
                while (it.hasNext()) {
                    String nombreInve = it.next();
                    if (!archivosEnDisco.contains(nombreInve)) {
                        LoggerServicio.registrarAlerta("INTEGRIDAD", "El archivo " + nombreInve + " ha sido eliminado.");
                        it.remove();
                    }
                }

                Thread.sleep(5000); // Espera 5 segundos para el próximo escaneo
            } catch (InterruptedException e) {
                activo = false;
            }
        }
    }

}
