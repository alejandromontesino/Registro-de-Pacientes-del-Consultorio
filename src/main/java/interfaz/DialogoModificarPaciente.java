package interfaz;

import gestorServicios.Controlador;
import modelo.Paciente;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Diálogo independiente para modificar los datos personales de un paciente.
 * El número de historia (PK) NO es editable.
 */
public class DialogoModificarPaciente extends JDialog {

    private Controlador controlador;
    private PanelLista panelLista;

    private JTextField txtBuscarCarnet;
    private JButton btnBuscar;

    private JTextField txtHistoria, txtCarnet, txtNombre, txtPrimerApellido,
            txtSegundoApellido, txtFechaNacimiento, txtDireccion,
            txtManzana, txtConsultorio;
    private JComboBox<String> comboSexo, comboGrupo;
    private JButton btnGuardar, btnCancelar;

    private Paciente pacienteActual;

    public DialogoModificarPaciente(Frame owner, Controlador controlador, PanelLista panelLista) {
        super(owner, "Modificar paciente", true);
        this.controlador = controlador;
        this.panelLista = panelLista;

        setSize(520, 620);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(10, 10));

        // ===== Panel de búsqueda (NORTH) =====
        JPanel panelBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        panelBusqueda.setBorder(BorderFactory.createTitledBorder("Buscar paciente"));
        txtBuscarCarnet = new JTextField(12);
        btnBuscar = new JButton("Buscar por carné");
        panelBusqueda.add(new JLabel("Carné:"));
        panelBusqueda.add(txtBuscarCarnet);
        panelBusqueda.add(btnBuscar);
        add(panelBusqueda, BorderLayout.NORTH);

        // ===== Formulario (CENTER) =====
        JPanel form = new JPanel(new GridLayout(11, 2, 5, 5));
        form.setBorder(BorderFactory.createTitledBorder("Datos del paciente"));

        txtHistoria = new JTextField();
        txtHistoria.setEnabled(false); // PK no editable
        txtCarnet = new JTextField();
        txtNombre = new JTextField();
        txtPrimerApellido = new JTextField();
        txtSegundoApellido = new JTextField();
        txtFechaNacimiento = new JTextField("YYYY-MM-DD");
        txtDireccion = new JTextField();
        txtManzana = new JTextField();
        txtConsultorio = new JTextField();
        comboSexo = new JComboBox<>(new String[]{"M", "F"});
        comboGrupo = new JComboBox<>(new String[]{"I", "II", "III", "IV"});

        form.add(new JLabel("N.º Historia (no editable):")); form.add(txtHistoria);
        form.add(new JLabel("Carné (11 caracteres):"));      form.add(txtCarnet);
        form.add(new JLabel("Nombre:"));                     form.add(txtNombre);
        form.add(new JLabel("Primer apellido:"));            form.add(txtPrimerApellido);
        form.add(new JLabel("Segundo apellido:"));           form.add(txtSegundoApellido);
        form.add(new JLabel("Fecha nacimiento:"));           form.add(txtFechaNacimiento);
        form.add(new JLabel("Sexo:"));                       form.add(comboSexo);
        form.add(new JLabel("Dirección:"));                  form.add(txtDireccion);
        form.add(new JLabel("Manzana:"));                    form.add(txtManzana);
        form.add(new JLabel("Grupo dispensarial:"));         form.add(comboGrupo);
        form.add(new JLabel("N.º Consultorio:"));            form.add(txtConsultorio);

        add(form, BorderLayout.CENTER);

        // ===== Botones (SOUTH) =====
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        btnGuardar = new JButton("Guardar cambios");
        btnCancelar = new JButton("Cancelar");
        botones.add(btnGuardar);
        botones.add(btnCancelar);
        add(botones, BorderLayout.SOUTH);

        // ===== Eventos =====
        btnBuscar.addActionListener(e -> buscar());
        btnGuardar.addActionListener(e -> guardar());
        btnCancelar.addActionListener(e -> dispose());

        txtBuscarCarnet.addActionListener(e -> buscar());
    }

    private void buscar() {
        String carnet = txtBuscarCarnet.getText().trim();
        if (carnet.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese un carné para buscar",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Paciente p = controlador.buscarPorCarnet(carnet);
        if (p == null) {
            JOptionPane.showMessageDialog(this, "No existe paciente con ese carné",
                    "No encontrado", JOptionPane.INFORMATION_MESSAGE);
            limpiarFormulario();
            pacienteActual = null;
            return;
        }

        pacienteActual = p;
        cargarEnFormulario(p);
    }

    private void cargarEnFormulario(Paciente p) {
        txtHistoria.setText(String.valueOf(p.getNumHistoria()));
        txtCarnet.setText(p.getCarnet());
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

    private void guardar() {
        if (pacienteActual == null) {
            JOptionPane.showMessageDialog(this,
                    "Primero busque un paciente por carné",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!validarCampos()) return;

        try {
            int numConsultorio = Integer.parseInt(txtConsultorio.getText().trim());
            LocalDate fechaNac = LocalDate.parse(txtFechaNacimiento.getText().trim());

            if (fechaNac.isAfter(LocalDate.now())) {
                JOptionPane.showMessageDialog(this,
                        "La fecha de nacimiento no puede ser futura",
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

            // Actualizamos el objeto original (misma referencia) para no romper el nodo
            pacienteActual.setCarnet(txtCarnet.getText().trim());
            pacienteActual.setNombre(txtNombre.getText().trim());
            pacienteActual.setPrimerApellido(txtPrimerApellido.getText().trim());
            String segundo = txtSegundoApellido.getText().trim();
            pacienteActual.setSegundoApellido(segundo.isEmpty() ? null : segundo);
            pacienteActual.setFechaNacimiento(fechaNac);
            pacienteActual.setSexo((String) comboSexo.getSelectedItem());
            pacienteActual.setDireccion(txtDireccion.getText().trim());
            pacienteActual.setManzana(txtManzana.getText().trim());
            pacienteActual.setGrupoDispensarial((String) comboGrupo.getSelectedItem());
            pacienteActual.setNumConsultorio(numConsultorio);

            controlador.modificarPaciente(pacienteActual);

            JOptionPane.showMessageDialog(this, "Paciente modificado correctamente");
            if (panelLista != null) panelLista.repaint();
            dispose();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "El número de consultorio debe ser numérico",
                    "Error", JOptionPane.ERROR_MESSAGE);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this,
                    "Fecha inválida. Use YYYY-MM-DD",
                    "Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error de BD: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean validarCampos() {
        if (txtCarnet.getText().trim().length() != 11) {
            JOptionPane.showMessageDialog(this,
                    "El carné debe tener exactamente 11 caracteres",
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
            JOptionPane.showMessageDialog(this,
                    "La fecha de nacimiento es obligatoria (YYYY-MM-DD)",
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

    private void limpiarFormulario() {
        txtHistoria.setText("");
        txtCarnet.setText("");
        txtNombre.setText("");
        txtPrimerApellido.setText("");
        txtSegundoApellido.setText("");
        txtFechaNacimiento.setText("YYYY-MM-DD");
        txtDireccion.setText("");
        txtManzana.setText("");
        txtConsultorio.setText("");
        comboSexo.setSelectedIndex(0);
        comboGrupo.setSelectedIndex(0);
    }
}