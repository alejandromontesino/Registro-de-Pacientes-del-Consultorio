package interfaz;

import gestorServicios.Controlador;
import modelo.Consulta;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class PanelConsultas extends JPanel {

    private Controlador controlador;
    private PanelLista panelLista;

    private JTextField txtHistoria, txtFecha, txtMotivo, txtObservaciones;
    private JComboBox<String> comboTipo;
    private JButton btnRegistrar, btnVerHistorial;
    private JTable tablaHistorial;
    private DefaultTableModel modeloTabla;

    public PanelConsultas(Controlador controlador) {
        this.controlador = controlador;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ===== Formulario (NORTH) =====
        JPanel form = new JPanel(new GridLayout(5, 2, 5, 5));
        form.setBorder(BorderFactory.createTitledBorder("Registrar consulta"));

        txtHistoria = new JTextField();
        txtFecha = new JTextField(LocalDate.now().toString());
        comboTipo = new JComboBox<>(new String[]{"Consulta en el local", "Visita de terreno"});
        txtMotivo = new JTextField();
        txtObservaciones = new JTextField();

        form.add(new JLabel("N.º Historia:"));   form.add(txtHistoria);
        form.add(new JLabel("Fecha:"));          form.add(txtFecha);
        form.add(new JLabel("Tipo:"));           form.add(comboTipo);
        form.add(new JLabel("Motivo:"));         form.add(txtMotivo);
        form.add(new JLabel("Observaciones:"));  form.add(txtObservaciones);

        add(form, BorderLayout.NORTH);

        // ===== Botones (panel propio, con altura fija) =====
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        btnRegistrar = new JButton("Registrar consulta");
        btnVerHistorial = new JButton("Ver historial del paciente");
        botones.add(btnRegistrar);
        botones.add(btnVerHistorial);

        // ===== Tabla histórico (CENTER, ocupa el resto) =====
        modeloTabla = new DefaultTableModel(
                new String[]{"Número", "Fecha", "Tipo", "Motivo", "Observaciones"}, 0);
        tablaHistorial = new JTable(modeloTabla);
        JScrollPane scroll = new JScrollPane(tablaHistorial);
        scroll.setBorder(BorderFactory.createTitledBorder("Histórico de consultas"));

        // ===== Panel central: botones arriba + tabla abajo =====
        JPanel centro = new JPanel(new BorderLayout(5, 5));
        centro.add(botones, BorderLayout.NORTH);
        centro.add(scroll, BorderLayout.CENTER);

        add(centro, BorderLayout.CENTER);

        // ===== Eventos =====
        btnRegistrar.addActionListener(e -> registrar());
        btnVerHistorial.addActionListener(e -> verHistorial());
    }

    public void setPanelLista(PanelLista panelLista) {
        this.panelLista = panelLista;
    }

    private void registrar() {
        try {
            Consulta c = new Consulta();
            c.setNumHistoria(Integer.parseInt(txtHistoria.getText().trim()));
            c.setFecha(LocalDate.parse(txtFecha.getText().trim()));
            c.setTipo((String) comboTipo.getSelectedItem());
            c.setMotivo(txtMotivo.getText().trim());
            c.setObservaciones(txtObservaciones.getText().trim());

            controlador.registrarConsulta(c);

            JOptionPane.showMessageDialog(this, "Consulta registrada correctamente");
            if (panelLista != null) panelLista.repaint();
            txtMotivo.setText("");
            txtObservaciones.setText("");

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Historia inválida");
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Fecha inválida. Use YYYY-MM-DD");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error de BD: " + ex.getMessage());
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void verHistorial() {
        try {
            int numHistoria = Integer.parseInt(txtHistoria.getText().trim());
            Consulta[] consultas = controlador.listarConsultasDePaciente(numHistoria);

            modeloTabla.setRowCount(0);
            for (Consulta c : consultas) {
                modeloTabla.addRow(new Object[]{
                        c.getNumero(), c.getFecha(), c.getTipo(), c.getMotivo(), c.getObservaciones()
                });
            }
            if (consultas.length == 0) {
                JOptionPane.showMessageDialog(this, "El paciente no tiene consultas registradas");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Historia inválida");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error de BD: " + ex.getMessage());
        }
    }
}