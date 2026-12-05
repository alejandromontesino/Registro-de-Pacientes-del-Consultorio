package interfaz;

import estructuras.NodoPaciente;
import gestorServicios.Controlador;
import modelo.Paciente;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class PanelPacientes extends JPanel {

    private Controlador controlador;
    private PanelLista panelLista;

    private JTextField txtHistoria, txtCarnet, txtNombre, txtPrimerApellido,
            txtSegundoApellido, txtFechaNacimiento, txtDireccion,
            txtManzana, txtConsultorio;
    private JComboBox<String> comboSexo, comboGrupo;
    private JButton btnRegistrar, btnBuscar, btnModificar, btnLimpiar, btnBaja;
    private JComboBox<String> comboMotivoBaja;
    private JButton btnDeshacer, btnVerHistorial;

    public PanelPacientes(Controlador controlador) {
        this.controlador = controlador;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridLayout(11, 2, 5, 5));
        form.setBorder(BorderFactory.createTitledBorder("Datos del paciente"));

        txtHistoria = new JTextField();
        txtCarnet = new JTextField();
        txtNombre = new JTextField();
        txtPrimerApellido = new JTextField();
        txtSegundoApellido = new JTextField();
        txtFechaNacimiento = new JTextField("YYYY-MM-DD");
        txtDireccion = new JTextField();
        txtManzana = new JTextField();
        txtConsultorio = new JTextField("1");
        comboSexo = new JComboBox<>(new String[]{"M", "F"});
        comboGrupo = new JComboBox<>(new String[]{"I", "II", "III", "IV"});

        form.add(new JLabel("N.º Historia:"));          form.add(txtHistoria);
        form.add(new JLabel("Carné (11 caracteres):")); form.add(txtCarnet);
        form.add(new JLabel("Nombre:"));                form.add(txtNombre);
        form.add(new JLabel("Primer apellido:"));       form.add(txtPrimerApellido);
        form.add(new JLabel("Segundo apellido:"));      form.add(txtSegundoApellido);
        form.add(new JLabel("Fecha nacimiento:"));      form.add(txtFechaNacimiento);
        form.add(new JLabel("Sexo:"));                  form.add(comboSexo);
        form.add(new JLabel("Dirección:"));             form.add(txtDireccion);
        form.add(new JLabel("Manzana:"));               form.add(txtManzana);
        form.add(new JLabel("Grupo dispensarial:"));    form.add(comboGrupo);
        form.add(new JLabel("N.º Consultorio:"));       form.add(txtConsultorio);

        add(form, BorderLayout.NORTH);

        JPanel botones = new JPanel(new FlowLayout());
        btnRegistrar = new JButton("Registrar");
        btnBuscar = new JButton("Buscar por carné");
        btnModificar = new JButton("Modificar");
        btnLimpiar = new JButton("Limpiar");
        btnBaja = new JButton("Dar de baja");
        btnDeshacer = new JButton("Deshacer última acción");
        btnVerHistorial = new JButton("Ver historial");

        botones.add(btnRegistrar);
        botones.add(btnBuscar);
        botones.add(btnModificar);
        botones.add(btnLimpiar);
        botones.add(btnBaja);
        botones.add(btnDeshacer);
        botones.add(btnVerHistorial);

        add(botones, BorderLayout.CENTER);

        JPanel panelBaja = new JPanel(new FlowLayout());
        panelBaja.setBorder(BorderFactory.createTitledBorder("Baja"));
        comboMotivoBaja = new JComboBox<>(new String[]{"Cambio de domicilio", "Fallecimiento"});
        panelBaja.add(new JLabel("Motivo:"));
        panelBaja.add(comboMotivoBaja);
        add(panelBaja, BorderLayout.SOUTH);

        btnRegistrar.addActionListener(e -> registrar());
        btnBuscar.addActionListener(e -> buscar());
        btnModificar.addActionListener(e -> abrirDialogoModificar());
        btnLimpiar.addActionListener(e -> limpiar());
        btnBaja.addActionListener(e -> darDeBaja());

        btnDeshacer.addActionListener(e -> {
            String nombreAccion = controlador.getNombreUltimaAccion();
            if (nombreAccion == null) {
                JOptionPane.showMessageDialog(this, "No hay acciones para deshacer.");
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this,
                    "¿Está seguro que desea deshacer la siguiente acción?\n\n" + nombreAccion,
                    "Confirmar deshacer", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    String msg = controlador.deshacerUltimaAccion();
                    JOptionPane.showMessageDialog(this, msg);
                    if (panelLista != null) panelLista.repaint();
                    limpiar();
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this, "Error al deshacer: " + ex.getMessage());
                }
            }
        });

        btnVerHistorial.addActionListener(e -> {
            String historial = controlador.mostrarHistorialRecursivo();
            JTextArea textArea = new JTextArea(historial);
            textArea.setEditable(false);
            textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
            JScrollPane scroll = new JScrollPane(textArea);
            scroll.setPreferredSize(new Dimension(550, 300));
            JOptionPane.showMessageDialog(this, scroll, "Historial de Operaciones",
                    JOptionPane.INFORMATION_MESSAGE);
        });
    }

    public void setPanelLista(PanelLista panelLista) {
        this.panelLista = panelLista;
    }

    private void abrirDialogoModificar() {
        Window ventana = SwingUtilities.getWindowAncestor(this);
        Frame owner = (ventana instanceof Frame) ? (Frame) ventana : null;
        DialogoModificarPaciente dialogo =
                new DialogoModificarPaciente(owner, controlador, panelLista);
        dialogo.setVisible(true);
    }

    // ============================================================
    // VALIDACIONES
    // ============================================================
    private boolean validarCampos() {
        if (txtHistoria.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "El número de historia es obligatorio",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (txtCarnet.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "El carné es obligatorio",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (txtCarnet.getText().trim().length() != 11) {
            JOptionPane.showMessageDialog(this, "El carné debe tener exactamente 11 caracteres",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (txtNombre.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "El nombre es obligatorio",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (txtPrimerApellido.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "El primer apellido es obligatorio",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (txtFechaNacimiento.getText().trim().isEmpty() ||
                txtFechaNacimiento.getText().trim().equals("YYYY-MM-DD")) {
            JOptionPane.showMessageDialog(this, "La fecha de nacimiento es obligatoria (YYYY-MM-DD)",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (txtDireccion.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "La dirección es obligatoria",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (txtManzana.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "La manzana es obligatoria",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (txtConsultorio.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "El número de consultorio es obligatorio",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }

    private void registrar() {
        if (!validarCampos()) return;

        try {
            int numHistoria = Integer.parseInt(txtHistoria.getText().trim());
            int numConsultorio = Integer.parseInt(txtConsultorio.getText().trim());
            LocalDate fechaNac = LocalDate.parse(txtFechaNacimiento.getText().trim());

            if (fechaNac.isAfter(LocalDate.now())) {
                JOptionPane.showMessageDialog(this, "La fecha de nacimiento no puede ser futura",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Validar que el consultorio exista en BD
            if (!controlador.existeConsultorio(numConsultorio)) {
                JOptionPane.showMessageDialog(this,
                        "El consultorio N.º " + numConsultorio + " no existe",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Paciente p = new Paciente();
            p.setNumHistoria(numHistoria);
            p.setCarnet(txtCarnet.getText().trim());
            p.setNombre(txtNombre.getText().trim());
            p.setPrimerApellido(txtPrimerApellido.getText().trim());
            String segundo = txtSegundoApellido.getText().trim();
            p.setSegundoApellido(segundo.isEmpty() ? null : segundo);
            p.setFechaNacimiento(fechaNac);
            p.setSexo((String) comboSexo.getSelectedItem());
            p.setDireccion(txtDireccion.getText().trim());
            p.setManzana(txtManzana.getText().trim());
            p.setGrupoDispensarial((String) comboGrupo.getSelectedItem());
            p.setNumConsultorio(numConsultorio);
            p.setActivo(true);

            NodoPaciente nuevo = controlador.registrarPaciente(p);

            if (panelLista != null && nuevo != null) {
                NodoPaciente anterior = encontrarAnterior(nuevo);
                panelLista.resaltar(anterior, nuevo, nuevo.getNext());
            }

            JOptionPane.showMessageDialog(this, "Paciente registrado correctamente");
            limpiar();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Historia y consultorio deben ser numéricos",
                    "Error", JOptionPane.ERROR_MESSAGE);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Fecha inválida. Use YYYY-MM-DD",
                    "Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error de BD: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private NodoPaciente encontrarAnterior(NodoPaciente nodo) {
        NodoPaciente actual = controlador.getLista().getHead();
        NodoPaciente anterior = null;
        while (actual != null && actual != nodo) {
            anterior = actual;
            actual = actual.getNext();
        }
        return anterior;
    }

    private void buscar() {
        String carnet = txtCarnet.getText().trim();
        if (carnet.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese un carné");
            return;
        }
        Paciente p = controlador.buscarPorCarnet(carnet);
        if (p == null) {
            JOptionPane.showMessageDialog(this, "No existe paciente con ese carné");
            return;
        }
        txtHistoria.setText(String.valueOf(p.getNumHistoria()));
        txtNombre.setText(p.getNombre());
        txtPrimerApellido.setText(p.getPrimerApellido());
        txtSegundoApellido.setText(p.getSegundoApellido() != null ? p.getSegundoApellido() : "");
        txtFechaNacimiento.setText(p.getFechaNacimiento().toString());
        comboSexo.setSelectedItem(p.getSexo());
        txtDireccion.setText(p.getDireccion());
        txtManzana.setText(p.getManzana());
        comboGrupo.setSelectedItem(p.getGrupoDispensarial());
        txtConsultorio.setText(String.valueOf(p.getNumConsultorio()));
    }

    private void darDeBaja() {
        try {
            int numHistoria = Integer.parseInt(txtHistoria.getText().trim());
            String motivo = (String) comboMotivoBaja.getSelectedItem();

            int confirm = JOptionPane.showConfirmDialog(this,
                    "¿Dar de baja al paciente " + numHistoria + "?\nMotivo: " + motivo,
                    "Confirmar baja", JOptionPane.YES_NO_OPTION);

            if (confirm != JOptionPane.YES_OPTION) return;

            controlador.darDeBaja(numHistoria, motivo);

            JOptionPane.showMessageDialog(this, "Paciente dado de baja");
            if (panelLista != null) panelLista.repaint();
            limpiar();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Historia inválida");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error de BD: " + ex.getMessage());
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void limpiar() {
        txtHistoria.setText("");
        txtCarnet.setText("");
        txtNombre.setText("");
        txtPrimerApellido.setText("");
        txtSegundoApellido.setText("");
        txtFechaNacimiento.setText("YYYY-MM-DD");
        txtDireccion.setText("");
        txtManzana.setText("");
        txtConsultorio.setText("1");
        comboSexo.setSelectedIndex(0);
        comboGrupo.setSelectedIndex(0);
    }
}