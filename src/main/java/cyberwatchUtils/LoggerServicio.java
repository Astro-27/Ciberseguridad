/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cyberwatchUtils;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

/**
 *
 * @author brian
 */

public class LoggerServicio {
    private static final String ARCHIVO_LOG = "log_sdas.txt";
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm:ss");
    
    // Esta es la "conexión" a la interfaz
    private static JTextArea areaTextoGUI;

    // Método para conectar la interfaz con el logger
    public static void setAreaTexto(JTextArea area) {
        areaTextoGUI = area;
    }

    public static synchronized void registrarAlerta(String modulo, String mensaje) {
        String horaActual = LocalDateTime.now().format(FORMATO_HORA);
        String lineaLog = String.format("[%s] [%s] %s", horaActual, modulo.toUpperCase(), mensaje);

        // 1. Guardar en el archivo (Como ya lo hacías)
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ARCHIVO_LOG, true))) {
            writer.write(lineaLog);
            writer.newLine();
        } catch (IOException e) {
            System.err.println("Error en log: " + e.getMessage());
        }

        // 2. ¡NUEVO! Mostrar en la interfaz gráfica
        if (areaTextoGUI != null) {
            // Usamos invokeLater para que no se trabe la ventana
            SwingUtilities.invokeLater(() -> {
                areaTextoGUI.append(lineaLog + "\n");
            });
        }
    }
}