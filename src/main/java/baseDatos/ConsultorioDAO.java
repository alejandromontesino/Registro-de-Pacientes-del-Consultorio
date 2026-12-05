package baseDatos;

import modelo.Consultorio;

import java.sql.*;

public class ConsultorioDAO {

    private Connection conexion;

    public ConsultorioDAO(Connection conexion) {
        this.conexion = conexion;
    }

    // ============================================
    // OBTENER POR NÚMERO
    // ============================================
    public Consultorio obtener(int numero) throws SQLException {
        String sql = "SELECT * FROM consultorio WHERE num_consultorio = ?";

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, numero);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearConsultorio(rs);
                }
                return null;
            }
        }
    }

    // ============================================
    // OBTENER TODOS
    // ============================================
    public Consultorio[] obtenerTodos() throws SQLException {
        int total = contarTodos();
        Consultorio[] consultorios = new Consultorio[total];

        String sql = "SELECT * FROM consultorio ORDER BY num_consultorio";

        try (PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            int i = 0;
            while (rs.next()) {
                consultorios[i++] = mapearConsultorio(rs);
            }
        }
        return consultorios;
    }

    private int contarTodos() throws SQLException {
        String sql = "SELECT COUNT(*) FROM consultorio";
        try (PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        }
    }

    // ============================================
    // MAPEAR FILA → OBJETO
    // ============================================
    private Consultorio mapearConsultorio(ResultSet rs) throws SQLException {
        Consultorio c = new Consultorio();
        c.setNumConsultorio(rs.getInt("num_consultorio"));
        c.setPoliclinico(rs.getString("policlinico"));
        c.setMedicoResponsable(rs.getString("medico_responsable"));
        c.setEnfermeraResponsable(rs.getString("enfermera_responsable"));
        return c;
    }

    // ============================================
// EXISTE POR NÚMERO
// ============================================
    public boolean existe(int numero) throws SQLException {
        String sql = "SELECT 1 FROM consultorio WHERE num_consultorio = ?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, numero);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}