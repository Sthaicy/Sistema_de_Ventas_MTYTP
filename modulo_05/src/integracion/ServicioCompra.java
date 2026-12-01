package integracion;

import java.sql.*;
import java.util.ArrayList;
import modelo.*;

public class ServicioCompra {
    public static ArrayList<LineaCompra> carrito(Connection cn, int carrito, int cliente) throws SQLException {
        ArrayList<LineaCompra> lineas=new ArrayList<>();
        String sql="SELECT p.id_producto,p.id_categoria,p.nombre,dc.cantidad,p.precio_venta FROM detalle_carrito dc "
        + "JOIN carritos c ON c.id_carrito=dc.id_carrito JOIN productos p ON p.id_producto=dc.id_producto "
        + "WHERE c.id_carrito=? AND c.id_cliente=? AND c.estado='ACTIVO' ORDER BY p.id_producto";
        try (PreparedStatement ps=cn.prepareStatement(sql)) {
            ps.setInt(1,carrito);
            ps.setInt(2,cliente);
            try (ResultSet rs=ps.executeQuery()) {
                while (rs.next()) lineas.add(new LineaCompra(rs.getInt(1),rs.getInt(2),rs.getString(3),rs.getInt(4),rs.getDouble(5)));
            }
        }
        if (lineas.isEmpty()) throw new SQLException("El carrito está vacío o ya se convirtió en pedido.");
        return lineas;
    }
    public static ArrayList<LineaCompra> productoLive(Connection cn, int live, int producto, int cantidad) throws SQLException {
        ArrayList<LineaCompra> lineas=new ArrayList<>();
        try (PreparedStatement ps=cn.prepareStatement("SELECT p.id_categoria,p.nombre,lp.precio_live FROM live_productos lp JOIN productos p ON p.id_producto=lp.id_producto WHERE lp.id_live=? AND p.id_producto=?")) {
            ps.setInt(1,live);
            ps.setInt(2,producto);
            try (ResultSet rs=ps.executeQuery()) {
                if (!rs.next() || cantidad<=0) throw new SQLException("Producto o cantidad inválidos.");
                lineas.add(new LineaCompra(producto,rs.getInt(1),rs.getString(2),cantidad,rs.getDouble(3)));
            }
        }
        return lineas;
    }
    public static double envio(Connection cn,String modalidad) throws SQLException {
        return modalidad.equals("PUNTO_Y_HORARIO") ? DatosSistema.parametro(cn,"COSTO_ENVIO",10) : 0;
    }
    public static int comprarCarrito(int carrito,int cliente,String modalidad,String retira,String ci,
    Integer horario,String cupon,String metodo,String transaccion,double pagado) throws SQLException {
        Sesion.exigir("CLIENTE");
        if (cliente!=Sesion.idCliente) throw new SQLException("El carrito no corresponde a la sesión.");
        try (Connection cn=ConexionSistema.conectar()) {
            cn.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            cn.setAutoCommit(false);
            try {
                try (PreparedStatement ps=cn.prepareStatement("SELECT id_carrito FROM carritos WHERE id_carrito=? AND id_cliente=? AND estado='ACTIVO' FOR UPDATE")) {
                    ps.setInt(1,carrito);
                    ps.setInt(2,cliente);
                    try (ResultSet rs=ps.executeQuery()) {
                        if (!rs.next()) throw new SQLException("El carrito ya fue comprado.");
                    }
                }
                ArrayList<LineaCompra> lineas=carrito(cn,carrito,cliente);
                for (LineaCompra linea:lineas) {
                    Stock.bloquear(cn,linea.idProducto);
                    if (Stock.disponible(cn,linea.idProducto)<linea.cantidad) throw new SQLException("Stock insuficiente: "+linea.nombre);
                }
                int venta=guardar(cn,lineas,cliente,null,modalidad,retira,ci,horario,cupon,metodo,transaccion,pagado);
                try (PreparedStatement ps=cn.prepareStatement("UPDATE carritos SET estado='CONVERTIDO' WHERE id_carrito=?")) {
                    ps.setInt(1,carrito);
                    ps.executeUpdate();
                }
                cn.commit();
                return venta;
            } catch (SQLException | RuntimeException e) {
                cn.rollback();
                throw e;
            }
        }
    }
    public static int comprarLive(int live,int producto,int cantidad,int apartado,String cupon,
    String metodo,String transaccion,double pagado) throws SQLException {
        Sesion.exigir("CLIENTE");
        try (Connection cn=ConexionSistema.conectar()) {
            cn.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            cn.setAutoCommit(false);
            try {
                bloquearLive(cn,live);
                if (apartado>0) {
                    try (PreparedStatement ps=cn.prepareStatement("SELECT id_producto,cantidad FROM apartados WHERE id_apartado=? AND id_live=? AND id_cliente=? AND estado='ACTIVO' AND fecha_expiracion>NOW() FOR UPDATE")) {
                        ps.setInt(1,apartado);
                        ps.setInt(2,live);
                        ps.setInt(3,Sesion.idCliente);
                        try (ResultSet rs=ps.executeQuery()) {
                            if (!rs.next()) throw new SQLException("La reserva venció o ya fue utilizada.");
                            producto=rs.getInt(1);
                            cantidad=rs.getInt(2);
                        }
                    }
                }
                Stock.bloquear(cn,producto);
                if (disponibleLive(cn,live,producto,apartado)<cantidad || Stock.fisico(cn,producto)<cantidad)
                throw new SQLException("No hay stock suficiente en el live.");
                ArrayList<LineaCompra> lineas=productoLive(cn,live,producto,cantidad);
                int venta=guardar(cn,lineas,Sesion.idCliente,live,"RECOJO_EN_TIENDA","","",null,cupon,metodo,transaccion,pagado);
                try (PreparedStatement ps=cn.prepareStatement("UPDATE live_productos SET cantidad=cantidad-? WHERE id_live=? AND id_producto=?")) {
                    ps.setInt(1,cantidad);
                    ps.setInt(2,live);
                    ps.setInt(3,producto);
                    ps.executeUpdate();
                }
                if (apartado>0) try (PreparedStatement ps=cn.prepareStatement("UPDATE apartados SET estado='CONFIRMADO' WHERE id_apartado=?")) {
                    ps.setInt(1,apartado);
                    ps.executeUpdate();
                }
                cn.commit();
                return venta;
            } catch (SQLException | RuntimeException e) {
                cn.rollback();
                throw e;
            }
        }
    }
    public static void bloquearLive(Connection cn,int live) throws SQLException {
        try (PreparedStatement ps=cn.prepareStatement("SELECT id_live FROM lives WHERE id_live=? AND estado='EN_CURSO' AND TIMESTAMP(fecha,hora_inicio)<=NOW() AND TIMESTAMP(fecha,hora_fin)>NOW() FOR UPDATE")) {
            ps.setInt(1,live);
            try (ResultSet rs=ps.executeQuery()) {
                if (!rs.next()) throw new SQLException("El live está cerrado o fuera de horario.");
            }
        }
    }
    public static int disponibleLive(Connection cn,int live,int producto,int excluir) throws SQLException {
        String sql="SELECT lp.cantidad-COALESCE((SELECT SUM(a.cantidad) FROM apartados a WHERE a.id_live=lp.id_live AND a.id_producto=lp.id_producto AND a.estado='ACTIVO' AND a.fecha_expiracion>NOW() AND a.id_apartado<>?),0) FROM live_productos lp WHERE id_live=? AND id_producto=?";
        try (PreparedStatement ps=cn.prepareStatement(sql)) {
            ps.setInt(1,excluir);
            ps.setInt(2,live);
            ps.setInt(3,producto);
            try (ResultSet rs=ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }
    public static void reservar(int live,int producto,int cantidad,int minutos) throws SQLException {
        Sesion.exigir("CLIENTE");
        try (Connection cn=ConexionSistema.conectar()) {
            cn.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            cn.setAutoCommit(false);
            try {
                bloquearLive(cn,live);
                Stock.bloquear(cn,producto);
                if (cantidad<=0 || minutos<=0 || disponibleLive(cn,live,producto,0)<cantidad) throw new SQLException("Cantidad o plazo de reserva no disponibles.");
                String sql="INSERT INTO apartados(id_live,id_producto,id_cliente,cantidad,fecha_apartado,fecha_expiracion,estado) SELECT id_live,?,?,?,NOW(),LEAST(DATE_ADD(NOW(),INTERVAL ? MINUTE),TIMESTAMP(fecha,hora_fin)),'ACTIVO' FROM lives WHERE id_live=?";
                try (PreparedStatement ps=cn.prepareStatement(sql)) {
                    ps.setInt(1,producto);
                    ps.setInt(2,Sesion.idCliente);
                    ps.setInt(3,cantidad);
                    ps.setInt(4,minutos);
                    ps.setInt(5,live);
                    ps.executeUpdate();
                }
                DatosSistema.auditar(cn,"RESERVAR","lives",live,"Apartado de producto "+producto);
                cn.commit();
            } catch (SQLException | RuntimeException e) {
                cn.rollback();
                throw e;
            }
        }
    }
    private static int guardar(Connection cn,ArrayList<LineaCompra> lineas,int cliente,Integer live,
    String modalidad,String retira,String ci,Integer horario,String cupon,String metodo,
    String transaccion,double pagado) throws SQLException {
        if (transaccion.trim().isEmpty()) throw new SQLException("Escriba un número de transacción simulado.");
        ResultadoCompra r=new CalculoPromociones().calcular(cn,lineas,cliente,live,cupon,envio(cn,modalidad));
        if (CalculoPromociones.redondear(pagado)!=r.total) throw new SQLException("El monto pagado debe coincidir con el total actualizado: "+r.total);
        int modalidadId;
        try (PreparedStatement ps=cn.prepareStatement("SELECT id_modalidad_entrega FROM modalidades_entrega WHERE nombre=? AND activo=1")) {
            ps.setString(1,modalidad);
            try (ResultSet rs=ps.executeQuery()) {
                if (!rs.next()) throw new SQLException("Modalidad no disponible.");
                modalidadId=rs.getInt(1);
            }
        }
        if (modalidad.equals("PUNTO_Y_HORARIO")) comprobarHorario(cn,horario);
        int pedido;
        String sql="INSERT INTO pedidos(id_cliente,estado,subtotal,descuento,costo_envio,total,id_modalidad_entrega,nombre_retira,ci_retira,id_horario) VALUES (?,'PENDIENTE',?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps=cn.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1,cliente);
            ps.setDouble(2,r.subtotal);
            ps.setDouble(3,r.descuento);
            ps.setDouble(4,r.envio);
            ps.setDouble(5,r.total);
            ps.setInt(6,modalidadId);
            ps.setString(7,retira);
            if (ci==null || ci.trim().isEmpty()) ps.setNull(8,Types.INTEGER);
            else {
                try {
                    ps.setInt(8,Integer.parseInt(ci.trim()));
                } catch (NumberFormatException e) {
                    throw new SQLException("El CI debe ser numérico.");
                }
            }
            if (horario==null) ps.setNull(9,Types.INTEGER);
            else ps.setInt(9,horario);
            ps.executeUpdate();
            pedido=DatosSistema.clave(ps);
        }
        int venta;
        try (PreparedStatement ps=cn.prepareStatement("INSERT INTO ventas(id_cliente,canal,id_live,id_pedido,total,estado) VALUES (?,?,?,?,?,'CONFIRMADA')",Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1,cliente);
            ps.setString(2,live==null ? "TIENDA" : "LIVE");
            if (live==null) ps.setNull(3,Types.INTEGER);
            else ps.setInt(3,live);
            ps.setInt(4,pedido);
            ps.setDouble(5,r.total);
            ps.executeUpdate();
            venta=DatosSistema.clave(ps);
        }
        for (LineaCompra linea:lineas) {
            insertarDetalle(cn,"detalle_pedidos","id_pedido",pedido,linea);
            insertarDetalle(cn,"detalle_ventas","id_venta",venta,linea);
            Stock.movimiento(cn,linea.idProducto,"SALIDA",linea.cantidad,"Venta #"+venta);
        }
        try (PreparedStatement ps=cn.prepareStatement("INSERT INTO pagos(id_pedido,numero_transaccion,metodo,monto,fecha) VALUES (?,?,?,?,NOW())")) {
            ps.setInt(1,pedido);
            ps.setString(2,transaccion.trim());
            ps.setString(3,metodo);
            ps.setDouble(4,pagado);
            ps.executeUpdate();
        }
        historial(cn,pedido,null,"PENDIENTE");
        try (PreparedStatement ps=cn.prepareStatement("UPDATE pedidos SET estado='CONFIRMADO' WHERE id_pedido=?")) {
            ps.setInt(1,pedido);
            ps.executeUpdate();
        }
        historial(cn,pedido,"PENDIENTE","CONFIRMADO");
        new CalculoPromociones().registrarUso(cn,r,cliente,venta);
        DatosSistema.auditar(cn,"VENTA","ventas",venta,r.promocion+". Pedido "+pedido);
        return venta;
    }
    private static void insertarDetalle(Connection cn,String tabla,String campo,int id,LineaCompra l) throws SQLException {
        String sql="INSERT INTO "+tabla+" ("+campo+",id_producto,cantidad,precio_unitario,descuento,subtotal) VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps=cn.prepareStatement(sql)) {
            ps.setInt(1,id);
            ps.setInt(2,l.idProducto);
            ps.setInt(3,l.cantidad);
            ps.setDouble(4,l.precio);
            ps.setDouble(5,l.descuento);
            ps.setDouble(6,l.total());
            ps.executeUpdate();
        }
    }
    public static void historial(Connection cn,int pedido,String anterior,String nuevo) throws SQLException {
        try (PreparedStatement ps=cn.prepareStatement("INSERT INTO historial_estado_pedido(id_pedido,estado_anterior,estado_nuevo,id_usuario) VALUES (?,?,?,?)")) {
            ps.setInt(1,pedido);
            ps.setString(2,anterior);
            ps.setString(3,nuevo);
            ps.setInt(4,Sesion.idUsuario);
            ps.executeUpdate();
        }
    }
    private static void comprobarHorario(Connection cn,Integer horario) throws SQLException {
        if (horario==null) throw new SQLException("Seleccione un horario de entrega.");
        try (PreparedStatement ps=cn.prepareStatement("SELECT capacidad FROM horarios_entrega WHERE id_horario=? AND activo=1 AND TIMESTAMP(dia,hora_inicio)>NOW() FOR UPDATE")) {
            ps.setInt(1,horario);
            try (ResultSet rs=ps.executeQuery()) {
                if (!rs.next()) throw new SQLException("El horario ya venció.");
                int capacidad=rs.getInt(1);
                try (PreparedStatement contar=cn.prepareStatement("SELECT COUNT(*) FROM pedidos WHERE id_horario=? AND estado NOT IN ('CANCELADO','ENTREGADO')")) {
                    contar.setInt(1,horario);
                    try (ResultSet pedidos=contar.executeQuery()) {
                        pedidos.next();
                        if (pedidos.getInt(1)>=capacidad) throw new SQLException("El horario ya no tiene cupos.");
                    }
                }
            }
        }
    }
}
