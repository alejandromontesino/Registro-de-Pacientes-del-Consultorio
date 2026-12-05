package gestorServicios;

import baseDatos.ConexionBD;
import baseDatos.ConsultaDAO;
import baseDatos.ConsultorioDAO;
import baseDatos.PacienteDAO;
import estructuras.ListaPaciente;
import estructuras.LinkedStack;
import estructuras.Nodo;
import estructuras.NodoPaciente;
import modelo.Consulta;
import modelo.Paciente;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;

public class Controlador {

    private Connection conexion;
    private PacienteDAO pacienteDAO;
    private ConsultaDAO consultaDAO;
    private ConsultorioDAO consultorioDAO;
    private ListaPaciente lista;
    private LinkedStack<Accion> historial;

    public Controlador() throws SQLException {
        this.conexion = ConexionBD.obtenerConexion();
        this.pacienteDAO = new PacienteDAO(conexion);
        this.consultaDAO = new ConsultaDAO(conexion);
        this.consultorioDAO = new ConsultorioDAO(conexion);
        this.lista = new ListaPaciente();
        this.historial = new LinkedStack<>();
        cargarPacientes();
    }

    private void cargarPacientes() throws SQLException {
        Paciente[] activos = pacienteDAO.obtenerActivos();
        for (Paciente p : activos) {
            lista.addPaciente(p);
        }
    }

    // ============================================
    // REGISTRAR PACIENTE
    // ============================================
    public NodoPaciente registrarPaciente(Paciente p) throws SQLException {
        if (lista.buscarCarnet(p.getCarnet()) != null) {
            throw new IllegalArgumentException("Ya existe un paciente con ese carné");
        }
        if (lista.buscarHistoria(p.getNumHistoria()) != null) {
            throw new IllegalArgumentException("Ya existe un paciente con ese número de historia");
        }

        // 1. BD
        pacienteDAO.insertar(p);

        // 2. Lista (devuelve el nodo insertado)
        NodoPaciente nuevo = lista.addPaciente(p);

        // 3. Historial solo si todo tuvo éxito
        historial.push(new Accion(Accion.Tipo.INSERTAR, p), "Se insertó un nuevo paciente");

        return nuevo;
    }

    // ============================================
    // MODIFICAR PACIENTE
    // ============================================
    public void modificarPaciente(Paciente p) throws SQLException {
        Paciente original = lista.buscarHistoria(p.getNumHistoria());
        if (original == null) {
            throw new IllegalArgumentException("No existe paciente con esa historia");
        }
        Paciente conMismoCarnet = lista.buscarCarnet(p.getCarnet());
        if (conMismoCarnet != null && conMismoCarnet.getNumHistoria() != p.getNumHistoria()) {
            throw new IllegalArgumentException("Ya existe otro paciente con ese carné");
        }

        // Guardar copia de los datos viejos ANTES de modificar (para poder deshacer)
        Paciente copiaVieja = original.copiar();

        // 1. BD
        pacienteDAO.actualizar(p);

        // 2. Lista
        lista.modificarPaciente(p);

        // 3. Historial con la copia vieja
        historial.push(new Accion(Accion.Tipo.MODIFICAR, copiaVieja),
                "Se modificaron los datos del paciente");
    }

    // ============================================
    // DAR DE BAJA
    // ============================================
    public void darDeBaja(int numHistoria, String motivo) throws SQLException {
        if (!motivo.equals("Cambio de domicilio") && !motivo.equals("Fallecimiento")) {
            throw new IllegalArgumentException("Motivo de baja inválido");
        }

        Paciente p = lista.buscarHistoria(numHistoria);
        if (p == null) {
            throw new IllegalArgumentException("El paciente no existe o ya está de baja");
        }

        // 1. BD (marcar inactivo)
        pacienteDAO.darDeBaja(numHistoria, motivo);

        // 2. Lista (eliminar nodo)
        lista.eliminar(numHistoria);

        // 3. Historial
        historial.push(new Accion(Accion.Tipo.ELIMINAR, p), "Se dio de baja al paciente");
    }

    // ============================================
    // HISTORIAL
    // ============================================
    public String getNombreUltimaAccion() {
        Nodo<Accion> ultimo = historial.top();
        if (ultimo == null) return null;
        return ultimo.getInfoAccion() + " -> " + ultimo.getInfo().toString();
    }

    public String deshacerUltimaAccion() throws SQLException {
        Nodo<Accion> nodoAccion = historial.pop();
        if (nodoAccion == null) {
            return "No hay acciones en el historial para deshacer.";
        }

        Accion accion = nodoAccion.getInfo();
        Paciente p = accion.getPaciente();

        switch (accion.getTipo()) {
            case INSERTAR:
                pacienteDAO.eliminar(p.getNumHistoria());
                lista.eliminar(p.getNumHistoria());
                return "Se deshizo la inserción del paciente " + p.getNombreCompleto();

            case MODIFICAR:
                // p es la copia vieja: restaura los datos anteriores
                pacienteDAO.actualizar(p);
                lista.modificarPaciente(p);
                return "Se revirtieron los cambios del paciente " + p.getNombreCompleto();

            case ELIMINAR:
                pacienteDAO.reactivar(p.getNumHistoria());
                lista.addPaciente(p);
                return "Se revirtió la baja del paciente " + p.getNombreCompleto();

            default:
                return "Acción desconocida";
        }
    }

    /**
     * Devuelve la frecuencia mínima de control (en días) para un grupo dispensarial.
     * Centraliza la regla de negocio para que la vista no la duplique.
     */
    public int frecuenciaGrupo(String grupo) {
        if (grupo == null) return 0;
        return switch (grupo) {
            case "I" -> 365;
            case "II" -> 182;
            case "III" -> 121;
            case "IV" -> 182;
            default -> 0;
        };
    }

    public String mostrarHistorialRecursivo() {
        StringBuilder sb = new StringBuilder("=== HISTORIAL DE OPERACIONES (Más reciente primero) ===\n\n");
        mostrarRecursivo(historial.getHead(), sb);
        if (sb.toString().equals("=== HISTORIAL DE OPERACIONES (Más reciente primero) ===\n\n")) {
            return "El historial está vacío.";
        }
        return sb.toString();
    }

    private void mostrarRecursivo(Nodo<Accion> nodo, StringBuilder sb) {
        if (nodo == null) return;
        sb.append("- ").append(nodo.getInfoAccion()).append(" -> ")
                .append(nodo.getInfo().toString()).append("\n");
        mostrarRecursivo(nodo.getNext(), sb);
    }

    // ============================================
    // BÚSQUEDAS Y REPORTES
    // ============================================
    public Paciente buscarPorCarnet(String carnet) { return lista.buscarCarnet(carnet); }
    public Paciente buscarPorHistoria(int numHistoria) { return lista.buscarHistoria(numHistoria); }
    public Consulta[] listarConsultasDePaciente(int numHistoria) throws SQLException { return consultaDAO.listarPorPaciente(numHistoria); }
    public Paciente[] obtenerVencidos(LocalDate fechaReferencia) { return lista.obtenerVencidos(fechaReferencia); }
    public int[] conteoPorGrupo() { return lista.conteoGrupo(); }
    public Paciente[] listarPorManzana(String manzana) { return lista.busquedaManzanas(manzana); }
    public int contarPacientes() { return lista.conteo(); }
    public boolean listaVacia() { return lista.esVacia(); }
    public ListaPaciente getLista() { return lista; }
    public Connection getConexion() { return conexion; }
    public void cerrar() { ConexionBD.cerrar(conexion); }

    // ============================================
    // VALIDAR CONSULTORIO
    // ============================================
    public boolean existeConsultorio(int numConsultorio) throws SQLException {
        return consultorioDAO.existe(numConsultorio);
    }

    // ============================================
    // REGISTRAR CONSULTA (con transacción)
    // ============================================
    public void registrarConsulta(Consulta c) throws SQLException {
        Paciente p = lista.buscarHistoria(c.getNumHistoria());
        if (p == null) {
            throw new IllegalArgumentException("El paciente no está activo o no existe");
        }

        if (c.getFecha().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de la consulta no puede ser futura");
        }

        boolean autoCommitOriginal = conexion.getAutoCommit();
        try {
            conexion.setAutoCommit(false);

            consultaDAO.insertar(c);
            pacienteDAO.actualizarFechaUltimaConsulta(c.getNumHistoria(), c.getFecha());

            conexion.commit();
            p.setFechaUltimaConsulta(c.getFecha());

        } catch (SQLException ex) {
            conexion.rollback();
            throw ex;
        } finally {
            conexion.setAutoCommit(autoCommitOriginal);
        }
    }
}