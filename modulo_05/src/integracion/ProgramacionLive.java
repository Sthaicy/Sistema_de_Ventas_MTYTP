package integracion;

import java.sql.*;
import java.util.ArrayList;
import java.util.Collections;
import modelo.LineaCompra;

public class ProgramacionLive {
    public static int guardar(Date fecha,Time inicio,Time fin,int anfitrion,ArrayList<LineaCompra> lineas) throws SQLException {
        Sesion.exigir("ANFITRION","ADMINISTRADOR");
        if (!Sesion.rol.equals("ADMINISTRADOR") && Sesion.idUsuario!=anfitrion) throw new SQLException("El anfitrión no corresponde a la sesión.");
        if (lineas.isEmpty() || !fin.after(inicio) || fecha.toLocalDate().atTime(inicio.toLocalTime()).isBefore(java.time.LocalDateTime.now())) throw new SQLException("Revise la fecha futura, las horas y el catálogo.");
        try (Connection cn=ConexionSistema.conectar()) {
            cn.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            cn.setAutoCommit(false);
            try {
                try (PreparedStatement ps=cn.prepareStatement("SELECT id_usuario FROM usuarios WHERE id_usuario=? AND activo=1 FOR UPDATE")) {
                    ps.setInt(1,anfitrion);
                    try (ResultSet rs=ps.executeQuery()) {
                        if (!rs.next()) throw new SQLException("Anfitrión no disponible.");
                    }
                }
                try (PreparedStatement ps=cn.prepareStatement("SELECT id_live FROM lives WHERE id_anfitrion=? AND fecha=? AND estado IN ('PROGRAMADO','EN_CURSO') AND hora_inicio<? AND hora_fin>?")) {
                    ps.setInt(1,anfitrion);
                    ps.setDate(2,fecha);
                    ps.setTime(3,fin);
                    ps.setTime(4,inicio);
                    try (ResultSet rs=ps.executeQuery()) {
                        if (rs.next()) throw new SQLException("El anfitrión ya tiene un live en ese horario.");
                    }
                }
                ArrayList<Integer> productos=new ArrayList<>();
                for (LineaCompra linea:lineas) productos.add(linea.idProducto);
                Collections.sort(productos);
                for (int producto:productos) Stock.bloquear(cn,producto);
                for (LineaCompra linea:lineas) if (linea.cantidad<=0 || linea.precio<0 || Stock.disponible(cn,linea.idProducto)<linea.cantidad) throw new SQLException("Stock insuficiente para "+linea.nombre);
                int live;
                try (PreparedStatement ps=cn.prepareStatement("INSERT INTO lives(fecha,hora_inicio,hora_fin,id_anfitrion,estado) VALUES (?,?,?,?,'PROGRAMADO')",Statement.RETURN_GENERATED_KEYS)) {
                    ps.setDate(1,fecha);
                    ps.setTime(2,inicio);
                    ps.setTime(3,fin);
                    ps.setInt(4,anfitrion);
                    ps.executeUpdate();
                    live=DatosSistema.clave(ps);
                }
                for (LineaCompra linea:lineas) try (PreparedStatement ps=cn.prepareStatement("INSERT INTO live_productos(id_live,id_producto,cantidad,precio_live) VALUES (?,?,?,?)")) {
                    ps.setInt(1,live);
                    ps.setInt(2,linea.idProducto);
                    ps.setInt(3,linea.cantidad);
                    ps.setDouble(4,linea.precio);
                    ps.executeUpdate();
                }
                DatosSistema.auditar(cn,"PROGRAMAR","lives",live,"Catálogo y horario registrados");
                cn.commit();
                return live;
            } catch (SQLException | RuntimeException e) {
                cn.rollback();
                throw e;
            }
        }
    }
}
