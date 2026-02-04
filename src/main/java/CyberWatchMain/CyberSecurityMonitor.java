/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package CyberWatchMain;

import CiberWatchHilos.*;
import cyberwatchUtils.LoggerServicio;
import javax.swing.*;
import java.awt.*;
import java.io.File;

public class CyberSecurityMonitor extends JFrame {
    private JTextArea areaLogs;
    private JTextField campoRuta; // Para mostrar la carpeta elegida
    private JButton btnSeleccionar, btnIniciar;
    private JLabel lblStatus;

    public CyberSecurityMonitor() {
        setTitle("CyberWatch SDAS - Protector ");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // --- Panel Superior: Selección de Carpeta ---
        JPanel panelNorte = new JPanel(new GridLayout(2, 1));
        
        JPanel panelSeleccion = new JPanel(new FlowLayout());
        campoRuta = new JTextField(30);
        campoRuta.setEditable(false); // Solo se llena con el selector
        btnSeleccionar = new JButton("Seleccionar Carpeta");
        panelSeleccion.add(new JLabel("Vigilar:"));
        panelSeleccion.add(campoRuta);
        panelSeleccion.add(btnSeleccionar);

        JPanel panelBotones = new JPanel(new FlowLayout());
        lblStatus = new JLabel("ESTADO: DETENIDO");
        lblStatus.setForeground(Color.RED);
        btnIniciar = new JButton("ARRANCAR SISTEMA");
        panelBotones.add(lblStatus);
        panelBotones.add(btnIniciar);

        panelNorte.add(panelSeleccion);
        panelNorte.add(panelBotones);
        add(panelNorte, BorderLayout.NORTH);

        // --- Panel Central: Consola de Logs ---
        // --- Panel Central: Consola de Logs (MODO NORMAL) ---
areaLogs = new JTextArea();
// Quitamos el color negro y el verde neón
        areaLogs.setBackground(Color.WHITE);
        areaLogs.setForeground(Color.BLACK);

// Opcional: Si quieres la letra normal de Windows, quita la línea de Font
// o déjala para que los logs sigan siendo fáciles de leer.
        areaLogs.setFont(new Font("SansSerif", Font.PLAIN, 12));

        areaLogs.setEditable(false);
        add(new JScrollPane(areaLogs), BorderLayout.CENTER);

        // --- Eventos ---
        btnSeleccionar.addActionListener(e -> abrirSelector());
        btnIniciar.addActionListener(e -> iniciarTodo());
    }

    private void abrirSelector() {
        // Implementación inspirada en el código de tu amigo
        JFileChooser selector = new JFileChooser();
        selector.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        int resultado = selector.showOpenDialog(this);

        if (resultado == JFileChooser.APPROVE_OPTION) {
            File carpeta = selector.getSelectedFile();
            campoRuta.setText(carpeta.getAbsolutePath());
        }
    }

    private void iniciarTodo() {
    String ruta = campoRuta.getText();
    if (ruta.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Parce, primero selecciona una carpeta.");
        return;
    }

    // --- EL CABLE QUE FALTABA ---
    // Le pasamos el JTextArea de esta clase al Logger antes de arrancar los hilos
    cyberwatchUtils.LoggerServicio.setAreaTexto(areaLogs); 

    btnIniciar.setEnabled(false);
    btnSeleccionar.setEnabled(false);
    lblStatus.setText("ESTADO: PROTEGIENDO");
    lblStatus.setForeground(new Color(0, 150, 0));

    // Arrancamos los hilos
    new MonitorIntegridad(ruta).start();
    new AnalizadorTrafico().start();
    new SimuladorProcesos().start();
    
    LoggerServicio.registrarAlerta("SISTEMA", "Monitoreo iniciado en: " + ruta);
}

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CyberSecurityMonitor().setVisible(true));
    }
}