package baseDatos;

import modelo.Consulta;

import java.sql.*;

public class ConsultaDAO {

    private Connection conexion;

    public ConsultaDAO(Connection conexion) {
        this.conexion = conexion;
    }

    // ============================================
    // INSERTAR
    // ============================================
    public void insertar(Consulta c) throws SQLException {
        String sql = """
            INSERT INTO consulta (num_historia, fecha, tipo, motivo, observaciones)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, c.getNumHistoria());
            ps.setDate(2, Date.valueOf(c.getFecha()));
            ps.setString(3, c.getTipo());
            ps.setString(4, c.getMotivo());
            ps.setString(5, c.getObservaciones());
            ps.executeUpdate();
        }
    }

    // ============================================
    // LISTAR POR PACIENTE
    // ============================================
    public Consulta[] listarPorPaciente(int numHistoria) throws SQLException {
        int total = contarPorPaciente(numHistoria);
        Consulta[] consultas = new Consulta[total];

        String sql = """
            SELECT * FROM consulta
            WHERE num_historia = ?
            ORDER BY fecha DESC
            """;

        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, numHistoria);
            try (ResultSet rs = ps.executeQuery()) {
                int i = 0;
                while (rs.next()) {
                    consultas[i++] = mapearConsulta(rs);
                }
            }
        }
        return consultas;
    }

    private int contarPorPaciente(int numHistoria) throws SQLException {
        String sql = "SELECT COUNT(*) FROM consulta WHERE num_historia = ?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, numHistoria);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
                return 0;
            }
        }
    }

    // ============================================
    // MAPEAR FILA → OBJETO
    // ============================================
    private Consulta mapearConsulta(ResultSet rs) throws SQLException {
        Consulta c = new Consulta();
        c.setNumero(rs.getInt("numero"));
        c.setNumHistoria(rs.getInt("num_historia"));
        c.setFecha(rs.getDate("fecha").toLocalDate());
        c.setTipo(rs.getString("tipo"));
        c.setMotivo(rs.getString("motivo"));
        c.setObservaciones(rs.getString("observaciones"));
        return c;
    }
}