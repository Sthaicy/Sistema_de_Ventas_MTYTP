package integracion;

import java.sql.*;
import javax.swing.table.DefaultTableModel;

public class ServicioPedidos {
    public static DefaultTableModel listar() throws SQLException {
        Sesion.exigir("TIENDA","ADMINISTRADOR");
        String sql="SELECT p.id_pedido AS Pedido,CONCAT(c.nombre,' ',COALESCE(c.apellido,'')) AS Cliente,p.fecha AS Fecha,p.estado AS Estado,m.nombre AS Modalidad,p.total AS Total,"
        + "COALESCE(CONCAT(pt.nombre,' ',h.dia,' ',h.hora_inicio),'') AS Punto_horario,"
        + "(SELECT COUNT(*) FROM pedidos otros WHERE otros.id_horario=p.id_horario AND otros.estado NOT IN ('CANCELADO','ENTREGADO')) AS Agrupados,"
        + "CASE WHEN m.nombre='DEPOSITO' AND p.estado NOT IN ('CANCELADO','ENTREGADO') AND TIMESTAMPDIFF(DAY,p.fecha,NOW())>COALESCE((SELECT CAST(valor AS UNSIGNED) FROM parametros_sistema WHERE nombre='DIAS_DEPOSITO'),30) THEN 'PENDIENTE DE RECLAMO' ELSE '' END AS Alerta "
        + "FROM pedidos p JOIN clientes c ON c.id_cliente=p.id_cliente JOIN modalidades_entrega m ON m.id_modalidad_entrega=p.id_modalidad_entrega LEFT JOIN horarios_entrega h ON h.id_horario=p.id_horario LEFT JOIN puntos_entrega pt ON pt.id_punto=h.id_punto ORDER BY p.fecha DESC";
        try (Connection cn=ConexionSistema.conectar(); Statement ps=cn.createStatement(); ResultSet rs=ps.executeQuery(sql)) {
            return dao.ReporteDAO.tabla(rs);
        }
    }
    public static DefaultTableModel historial(int pedido) throws SQLException {
        if (Sesion.idUsuario<=0) throw new SQLException("Inicie sesión.");
        try (Connection cn=ConexionSistema.conectar()) {
            if (Sesion.rol.equals("CLIENTE")) {
                try (PreparedStatement ps=cn.prepareStatement("SELECT 1 FROM pedidos WHERE id_pedido=? AND id_cliente=?")) {
                    ps.setInt(1,pedido);
                    ps.setInt(2,Sesion.idCliente);
                    try (ResultSet rs=ps.executeQuery()) {
                        if (!rs.next()) throw new SQLException("El pedido no pertenece al cliente.");
                    }
                }
            } else Sesion.exigir("TIENDA","ADMINISTRADOR");
            try (PreparedStatement ps=cn.prepareStatement("SELECT estado_anterior AS Anterior,estado_nuevo AS Nuevo,fecha_hora AS Fecha FROM historial_estado_pedido WHERE id_pedido=? ORDER BY id_historial")) {
                ps.setInt(1,pedido);
                try (ResultSet rs=ps.executeQuery()) {
                    return dao.ReporteDAO.tabla(rs);
                }
            }
        }
    }
    public static void cambiar(int pedido,boolean cancelar,String nombre,String ci) throws SQLException {
        Sesion.exigir("TIENDA","ADMINISTRADOR");
        try (Connection cn=ConexionSistema.conectar()) {
            cn.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            cn.setAutoCommit(false);
            try {
                String actual,modalidad;
                try (PreparedStatement ps=cn.prepareStatement("SELECT p.estado,m.nombre FROM pedidos p JOIN modalidades_entrega m ON m.id_modalidad_entrega=p.id_modalidad_entrega WHERE p.id_pedido=? FOR UPDATE")) {
                    ps.setInt(1,pedido);
                    try (ResultSet rs=ps.executeQuery()) {
                        if (!rs.next()) throw new SQLException("Pedido inexistente.");
                        actual=rs.getString(1);
                        modalidad=rs.getString(2);
                    }
                }
                String nuevo;
                if (cancelar) {
                    if (actual.equals("ENVIADO") || actual.equals("ENTREGADO") || actual.equals("CANCELADO")) throw new SQLException("Este pedido ya no se puede cancelar.");
                    nuevo="CANCELADO";
                    try (PreparedStatement ps=cn.prepareStatement("SELECT id_producto,cantidad FROM detalle_pedidos WHERE id_pedido=? ORDER BY id_producto")) {
                        ps.setInt(1,pedido);
                        try (ResultSet rs=ps.executeQuery()) {
                            while (rs.next()) {
                                Stock.bloquear(cn,rs.getInt(1));
                                Stock.movimiento(cn,rs.getInt(1),"ENTRADA",rs.getInt(2),"Cancelación pedido #"+pedido);
                            }
                        }
                    }
                    try (PreparedStatement ps=cn.prepareStatement("UPDATE ventas SET estado='CANCELADA' WHERE id_pedido=?")) {
                        ps.setInt(1,pedido);
                        ps.executeUpdate();
                    }
                } else {
                    switch (actual) {
                        case "CONFIRMADO": nuevo="PREPARACION";
                        break;
                        case "PREPARACION": nuevo=modalidad.equals("PUNTO_Y_HORARIO") ? "ENVIADO" : "LISTO_PARA_RECOGER";
                        break;
                        case "ENVIADO": nuevo="ENTREGADO";
                        break;
                        case "LISTO_PARA_RECOGER":
                        if (nombre.trim().isEmpty() || !ci.matches("[0-9]+")) throw new SQLException("Escriba nombre y CI de la persona que retira.");
                        try {
                            Integer.parseInt(ci);
                        } catch (NumberFormatException e) {
                            throw new SQLException("El CI es demasiado largo.");
                        }
                        nuevo="ENTREGADO";
                        break;
                        default: throw new SQLException("Este pedido no puede avanzar. Un pendiente requiere pago.");
                    }
                }
                try (PreparedStatement ps=cn.prepareStatement("UPDATE pedidos SET estado=?,nombre_retira=COALESCE(?,nombre_retira),ci_retira=COALESCE(?,ci_retira) WHERE id_pedido=?")) {
                    ps.setString(1,nuevo);
                    boolean retiro=actual.equals("LISTO_PARA_RECOGER") && nuevo.equals("ENTREGADO");
                    if (retiro) {
                        ps.setString(2,nombre.trim());
                        ps.setInt(3,Integer.parseInt(ci));
                    }
                    else {
                        ps.setNull(2,Types.VARCHAR);
                        ps.setNull(3,Types.INTEGER);
                    }
                    ps.setInt(4,pedido);
                    ps.executeUpdate();
                }
                ServicioCompra.historial(cn,pedido,actual,nuevo);
                DatosSistema.auditar(cn,"ESTADO_PEDIDO","pedidos",pedido,actual+" a "+nuevo);
                cn.commit();
            } catch (SQLException | RuntimeException e) {
                cn.rollback();
                throw e;
            }
        }
    }
}
