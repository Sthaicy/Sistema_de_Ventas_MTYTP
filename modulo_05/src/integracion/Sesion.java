package integracion;

import java.sql.*;

public class Sesion {
    public static int idUsuario;
    public static int idCliente;
    public static String rol = "";
    public static int clienteDeUsuario(int usuario) throws SQLException {
        try (Connection cn = ConexionSistema.conectar();
        PreparedStatement ps = cn.prepareStatement("SELECT id_cliente FROM clientes WHERE id_usuario = ? AND activo = 1")) {
            ps.setInt(1, usuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        throw new SQLException("El usuario no tiene un cliente asociado. Inicie sesión con una cuenta de cliente.");
    }
    public static void iniciar(int usuario, String nombreRol) throws SQLException {
        idUsuario = usuario;
        rol = nombreRol.toUpperCase();
        idCliente = rol.equals("CLIENTE") ? clienteDeUsuario(usuario) : 0;
    }
    public static void limpiar() {
        idUsuario = 0;
        idCliente = 0;
        rol = "";
    }
    public static void exigir(String... permitidos) throws SQLException {
        for (String permitido : permitidos) {
            if (idUsuario > 0 && rol.equals(permitido)) return;
        }
        throw new SQLException("Inicie sesión con un rol autorizado para esta operación.");
    }
}
