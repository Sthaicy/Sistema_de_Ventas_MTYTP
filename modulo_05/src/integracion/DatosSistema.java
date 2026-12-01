package integracion;

import java.sql.*;

public class DatosSistema {
    public static double parametro(Connection cn, String nombre, double defecto) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement("SELECT valor FROM parametros_sistema WHERE nombre = ? AND activo = 1")) {
            ps.setString(1, nombre);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Double.parseDouble(rs.getString(1));
            }
        }
        return defecto;
    }
    public static void auditar(Connection cn, String accion, String tabla, int id, String descripcion) throws SQLException {
        if (Sesion.idUsuario <= 0) return;
        String sql = "INSERT INTO auditoria (id_usuario, accion, tabla_afectada, id_registro, descripcion) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, Sesion.idUsuario);
            ps.setString(2, accion);
            ps.setString(3, tabla);
            ps.setInt(4, id);
            ps.setString(5, descripcion);
            ps.executeUpdate();
        }
    }
    public static int clave(PreparedStatement ps) throws SQLException {
        try (ResultSet rs = ps.getGeneratedKeys()) {
            if (rs.next()) return rs.getInt(1);
        }
        throw new SQLException("No se pudo obtener el identificador del registro.");
    }
}
