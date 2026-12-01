package integracion;

import java.sql.*;

public class Stock {
    // Todos los canales bloquean primero el producto antes de cambiar existencias.
    public static void bloquear(Connection cn, int producto) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement("SELECT id_producto FROM productos WHERE id_producto = ? AND activo = 1 FOR UPDATE")) {
            ps.setInt(1, producto);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new SQLException("El producto ya no está disponible.");
            }
        }
    }
    public static int fisico(Connection cn, int producto) throws SQLException {
        String sql = "SELECT COALESCE(SUM(CASE WHEN tipo_movimiento = 'ENTRADA' THEN cantidad ELSE -cantidad END),0) FROM movimientos_stock WHERE id_producto = ?";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, producto);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }
    public static int disponible(Connection cn, int producto) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement("SELECT f_stock_disponible(?)")) {
            ps.setInt(1, producto);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }
    public static void movimiento(Connection cn, int producto, String tipo, int cantidad, String motivo) throws SQLException {
        if (cantidad <= 0) throw new SQLException("La cantidad debe ser mayor que cero.");
        String sql = "INSERT INTO movimientos_stock (id_producto,tipo_movimiento,cantidad,motivo,id_usuario) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, producto);
            ps.setString(2, tipo);
            ps.setInt(3, cantidad);
            ps.setString(4, motivo);
            ps.setInt(5, Sesion.idUsuario);
            ps.executeUpdate();
        }
    }
}
