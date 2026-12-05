package baseDatos;

import modelo.Paciente;

import java.sql.*;
import java.time.LocalDate;

public class PacienteDAO {

    private Connection conexion;

    public PacienteDAO(Connection conexion) {
        this.conexion = conexion;
    }

    // ============================================
    // INSERTAR
    // ============================================
    public void insertar(Paciente p) throws SQLException {
        String sql = """
                INSERT INTO paciente (num_historia, carnet, nombre, primer_apellido,
                                      segundo_apellido, fecha_nacimiento, sexo, direccion,
                                      manzana, grupo_dispensarial, fecha_ultima_consulta,
                                      activo, num_consultorio)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, p.getNumHistoria());
            ps.setString(2, p.getCarnet());
            ps.setString(3, p.getNombre());
            ps.setString(4, p.getPrimerApellido());
            ps.setString(5, p.getSegundoApellido());
            ps.setDate(6, Date.valueOf(p.getFechaNacimiento()));
            ps.setString(7, p.getSexo());
            ps.setString(8, p.getDireccion());
            ps.setString(9, p.getManzana());
            ps.setString(10, p.getGrupoDispensarial());

            if (p.getFechaUltimaConsulta() != null) {
                ps.setDate(11, Date.valueOf(p.getFechaUltimaConsulta()));
            } else {
                ps.setNull(11, Types.DATE);
            }

            ps.setBoolean(12, p.isActivo());
            ps.setInt(13, p.getNumConsultorio());

            ps.executeUpdate();
        }
    }

    // ============================================
    // BUSCAR POR CARNET
    // ============================================
    public Paciente buscarPorCarnet(String carnet) throws SQLException {
        String sql = "SELECT * FROM paciente WHERE carnet = ?";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, carnet);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearPaciente(rs);
                }
                return null;
            }
        }
    }

    // ============================================
    // BUSCAR POR HISTORIA
    // ============================================
    public Paciente buscarPorHistoria(int numHistoria) throws SQLException {
        String sql = "SELECT * FROM paciente WHERE num_historia = ?";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, numHistoria);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearPaciente(rs);
                }
                return null;
            }
        }
    }

    // ============================================
    // OBTENER TODOS LOS ACTIVOS
    // ============================================
    public Paciente[] obtenerActivos() throws SQLException {
        // Primero contar cuántos hay
        int total = contarActivos();
        Paciente[] pacientes = new Paciente[total];

        String sql = """
                SELECT * FROM paciente
                WHERE activo = TRUE
                ORDER BY primer_apellido ASC, segundo_apellido ASC, nombre ASC
                """;

        try (PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            int i = 0;
            while (rs.next()) {
                pacientes[i++] = mapearPaciente(rs);
            }
        }
        return pacientes;
    }

    private int contarActivos() throws SQLException {
        String sql = "SELECT COUNT(*) FROM paciente WHERE activo = TRUE";
        try (PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        }
    }

    // ============================================
    // ACTUALIZAR DATOS PERSONALES
    // ============================================
    public void actualizar(Paciente p) throws SQLException {
        String sql = """
            UPDATE paciente
            SET carnet = ?, nombre = ?, primer_apellido = ?, segundo_apellido = ?,
                fecha_nacimiento = ?, sexo = ?, direccion = ?, manzana = ?,
                grupo_dispensarial = ?, num_consultorio = ?
            WHERE num_historia = ?
            """;

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, p.getCarnet());
            ps.setString(2, p.getNombre());
            ps.setString(3, p.getPrimerApellido());
            ps.setString(4, p.getSegundoApellido());
            ps.setDate(5, Date.valueOf(p.getFechaNacimiento()));
            ps.setString(6, p.getSexo());
            ps.setString(7, p.getDireccion());
            ps.setString(8, p.getManzana());
            ps.setString(9, p.getGrupoDispensarial());
            ps.setInt(10, p.getNumConsultorio());
            ps.setInt(11, p.getNumHistoria());
            ps.executeUpdate();
        }
    }

    // ============================================
    // DAR DE BAJA
    // ============================================
    public void darDeBaja(int numHistoria, String motivo) throws SQLException {
        String sql = """
                UPDATE paciente
                SET activo = FALSE,
                    motivo_baja = ?,
                    fecha_baja = CURRENT_DATE
                WHERE num_historia = ?
                """;

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, motivo);
            ps.setInt(2, numHistoria);
            ps.executeUpdate();
        }
    }

    // ============================================
    // ACTUALIZAR FECHA ÚLTIMA CONSULTA
    // ============================================
    public void actualizarFechaUltimaConsulta(int numHistoria, LocalDate fecha) throws SQLException {
        String sql = "UPDATE paciente SET fecha_ultima_consulta = ? WHERE num_historia = ?";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(fecha));
            ps.setInt(2, numHistoria);
            ps.executeUpdate();
        }
    }

    // ============================================
    // MAPEAR FILA → OBJETO
    // ============================================
    private Paciente mapearPaciente(ResultSet rs) throws SQLException {
        Paciente p = new Paciente();
        p.setNumHistoria(rs.getInt("num_historia"));
        p.setCarnet(rs.getString("carnet"));
        p.setNombre(rs.getString("nombre"));
        p.setPrimerApellido(rs.getString("primer_apellido"));
        p.setSegundoApellido(rs.getString("segundo_apellido"));
        p.setFechaNacimiento(rs.getDate("fecha_nacimiento").toLocalDate());
        p.setSexo(rs.getString("sexo"));
        p.setDireccion(rs.getString("direccion"));
        p.setManzana(rs.getString("manzana"));
        p.setGrupoDispensarial(rs.getString("grupo_dispensarial"));

        Date fechaUltima = rs.getDate("fecha_ultima_consulta");
        if (fechaUltima != null) {
            p.setFechaUltimaConsulta(fechaUltima.toLocalDate());
        }

        p.setActivo(rs.getBoolean("activo"));
        p.setMotivoBaja(rs.getString("motivo_baja"));

        Date fechaBaja = rs.getDate("fecha_baja");
        if (fechaBaja != null) {
            p.setFechaBaja(fechaBaja.toLocalDate());
        }

        p.setNumConsultorio(rs.getInt("num_consultorio"));
        return p;
    }

    // En PacienteDAO.java
    public void eliminar(int numHistoria) throws SQLException {
        String sql = "DELETE FROM paciente WHERE num_historia = ?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, numHistoria);
            ps.executeUpdate();
        }
    }

    // ============================================
    // REACTIVAR (deshacer una baja)
    // ============================================
    public void reactivar(int numHistoria) throws SQLException {
        String sql = """
                UPDATE paciente
                SET activo = TRUE,
                    motivo_baja = NULL,
                    fecha_baja = NULL
                WHERE num_historia = ?
                """;

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, numHistoria);
            ps.executeUpdate();
        }
    }
}