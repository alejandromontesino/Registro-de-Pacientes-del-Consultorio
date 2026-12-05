package interfaz;

import gestorServicios.Controlador;
import modelo.Paciente;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class PanelReportes extends JPanel {

    private Controlador controlador;
    private PanelLista panelLista;

    private JTable tablaVencidos, tablaGrupos, tablaManzanas;
    private JTextField txtManzana;
    private JButton btnActualizar;

    public PanelReportes(Controlador controlador) {
        this.controlador = controlador;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel botones = new JPanel(new FlowLayout());
        btnActualizar = new JButton("Actualizar reportes");
        txtManzana = new JTextField(10);
        JButton btnListarManzana = new JButton("Listar por manzana");
        botones.add(btnActualizar);
        botones.add(new JLabel("Manzana:"));
        botones.add(txtManzana);
        botones.add(btnListarManzana);
        add(botones, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();

        tablaVencidos = new JTable(new DefaultTableModel(
                new String[]{"Historia", "Paciente", "Grupo", "Días", "Frecuencia"}, 0));
        tabs.addTab("Control vencido", new JScrollPane(tablaVencidos));

        tablaGrupos = new JTable(new DefaultTableModel(
                new String[]{"Grupo", "Cantidad"}, 0));
        tabs.addTab("Por grupo", new JScrollPane(tablaGrupos));

        tablaManzanas = new JTable(new DefaultTableModel(
                new String[]{"Manzana", "Cantidad"}, 0));
        tabs.addTab("Por manzana", new JScrollPane(tablaManzanas));

        add(tabs, BorderLayout.CENTER);

        btnActualizar.addActionListener(e -> actualizar());
        btnListarManzana.addActionListener(e -> listarManzana());

        actualizar();
    }

    public void setPanelLista(PanelLista panelLista) {
        this.panelLista = panelLista;
    }

    private void actualizar() {
        // ===== Vencidos =====
        Paciente[] vencidos = controlador.obtenerVencidos(LocalDate.now());
        DefaultTableModel mV = (DefaultTableModel) tablaVencidos.getModel();
        mV.setRowCount(0);
        for (Paciente p : vencidos) {
            long dias = 0;
            if (p.getFechaUltimaConsulta() != null) {
                dias = ChronoUnit.DAYS.between(p.getFechaUltimaConsulta(), LocalDate.now());
            }
            mV.addRow(new Object[]{
                    p.getNumHistoria(), p.getNombreCompleto(),
                    p.getGrupoDispensarial(), dias,
                    controlador.frecuenciaGrupo(p.getGrupoDispensarial())
            });
        }

        // ===== Por grupo =====
        int[] conteos = controlador.conteoPorGrupo();
        String[] grupos = {"I", "II", "III", "IV"};
        DefaultTableModel mG = (DefaultTableModel) tablaGrupos.getModel();
        mG.setRowCount(0);
        for (int i = 0; i < grupos.length; i++) {
            mG.addRow(new Object[]{grupos[i], conteos[i]});
        }

        // ===== Por manzana (usando la estructura, sin java.util.Map) =====
        String[] manzanas = controlador.getLista().manzanasDistintas();
        int[] cantidades = controlador.getLista().conteoPorManzana(manzanas);

        DefaultTableModel mM = (DefaultTableModel) tablaManzanas.getModel();
        mM.setRowCount(0);
        for (int i = 0; i < manzanas.length; i++) {
            mM.addRow(new Object[]{manzanas[i], cantidades[i]});
        }
    }

    private void listarManzana() {
        String manzana = txtManzana.getText().trim();
        if (manzana.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese una manzana");
            return;
        }
        Paciente[] pacientes = controlador.listarPorManzana(manzana);
        if (pacientes == null || pacientes.length == 0) {
            JOptionPane.showMessageDialog(this, "No hay pacientes en esa manzana");
            return;
        }
        StringBuilder sb = new StringBuilder("Pacientes en manzana " + manzana + ":\n\n");
        for (Paciente p : pacientes) {
            sb.append(p.getNombreCompleto())
                    .append(" - Grupo ").append(p.getGrupoDispensarial()).append("\n");
        }
        JOptionPane.showMessageDialog(this, sb.toString());
    }
}