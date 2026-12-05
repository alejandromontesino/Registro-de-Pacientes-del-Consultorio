package interfaz;

import gestorServicios.Controlador;

import javax.swing.*;

public class VentanaPrincipal extends JFrame {

    private Controlador controlador;

    public VentanaPrincipal(Controlador controlador) {
        this.controlador = controlador;

        setTitle("Consultorio Médico de la Familia");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();

        PanelPacientes panelPacientes = new PanelPacientes(controlador);
        PanelConsultas panelConsultas = new PanelConsultas(controlador);
        PanelLista panelLista = new PanelLista(controlador);
        PanelReportes panelReportes = new PanelReportes(controlador);

        // Pasar referencias para que se actualicen entre sí
        panelPacientes.setPanelLista(panelLista);
        panelConsultas.setPanelLista(panelLista);
        panelReportes.setPanelLista(panelLista);

        tabs.addTab("Pacientes", panelPacientes);
        tabs.addTab("Consultas", panelConsultas);
        tabs.addTab("Lista enlazada", panelLista);
        tabs.addTab("Reportes", panelReportes);

        add(tabs);

        // Cerrar conexión al salir
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                controlador.cerrar();
            }
        });
    }
}