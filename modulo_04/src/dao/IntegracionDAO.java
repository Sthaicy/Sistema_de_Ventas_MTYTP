package dao;

import conexion.Conexion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Date;
import java.sql.SQLException;
import java.util.ArrayList;

public class IntegracionDAO {

    // 1. LISTAR PEDIDOS DE LA TIENDA
    public ArrayList<Object[]> listarPedidosTienda() {
        ArrayList<Object[]> lista = new ArrayList<>();

        String sql = "SELECT id_pedido, fecha, id_cliente, total, estado "
                   + "FROM pedidos pe "
                   + "WHERE NOT EXISTS (SELECT 1 FROM ventas v "
                   + "WHERE v.id_pedido = pe.id_pedido AND v.canal = 'LIVE') "
                   + "ORDER BY fecha DESC";

        try (Connection conexion = Conexion.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {
                Object[] pedido = {
                    resultado.getInt("id_pedido"),
                    resultado.getTimestamp("fecha"),
                    resultado.getInt("id_cliente"),
                    resultado.getDouble("total"),
                    resultado.getString("estado")
                };

                lista.add(pedido);
            }

        } catch (Exception e) {
            System.out.println("Error al consultar pedidos: " + e.getMessage());
        }

        return lista;
    }

    // 2. RESUMEN DE PEDIDOS AGRUPADOS POR ESTADO
    public ArrayList<Object[]> resumenPedidosPorEstado() {
        ArrayList<Object[]> lista = new ArrayList<>();

        String sql = "SELECT estado, "
                   + "COUNT(*) AS cantidad_pedidos, "
                   + "COALESCE(SUM(total), 0) AS monto_total "
                   + "FROM pedidos "
                   + "GROUP BY estado "
                   + "ORDER BY cantidad_pedidos DESC";

        try (Connection conexion = Conexion.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {
                Object[] fila = {
                    resultado.getString("estado"),
                    resultado.getInt("cantidad_pedidos"),
                    resultado.getDouble("monto_total")
                };

                lista.add(fila);
            }

        } catch (Exception e) {
            System.out.println("Error al resumir pedidos: " + e.getMessage());
        }

        return lista;
    }

    // 3. PEDIDOS ENTREGADOS POR PERIODO
    public ArrayList<Object[]> pedidosEntregadosPorPeriodo(Date desde, Date hasta) {
        ArrayList<Object[]> lista = new ArrayList<>();
        try {
            for (Object[] venta : ventasPorPeriodo(desde,hasta,0,"TODOS","DIA",1)) {
                Object[] dia = null;
                for (Object[] fila : lista) if (fila[0].equals(venta[0])) dia = fila;
                if (dia == null) {
                    dia = new Object[]{venta[0],0,0.0};
                    lista.add(dia);
                }
                dia[1] = ((Number)dia[1]).intValue() + ((Number)venta[2]).intValue();
                dia[2] = ((Number)dia[2]).doubleValue() + ((Number)venta[7]).doubleValue();
            }
        } catch (Exception e) {
            System.out.println("Error al consultar pedidos por periodo: " + e.getMessage());
        }
        return lista;
    }

    // 4. VENTAS DE LIVES POR PERIODO
    public ArrayList<Object[]> ventasLivePorPeriodo(Date desde, Date hasta) {
        ArrayList<Object[]> lista = new ArrayList<>();
        try {
            for (Object[] venta : ventasPorPeriodo(desde,hasta,0,"LIVE","DIA",0)) {
                lista.add(new Object[]{venta[0],venta[2],venta[7]});
            }
        } catch (Exception e) {
            System.out.println("Error al consultar ventas Live: " + e.getMessage());
        }
        return lista;
    }

    // 5. PRODUCTOS MAS VENDIDOS EN LIVE Y TIENDA
    public ArrayList<Object[]> productosMasVendidos(Date desde, Date hasta) {
        ArrayList<Object[]> lista = new ArrayList<>();
        try {
            for (Object[] producto : productosVendidos(desde,hasta,0,"TODOS",false,10)) {
                lista.add(new Object[]{producto[0],producto[2],producto[3],producto[4]});
            }
        } catch (Exception e) {
            System.out.println("Error al consultar productos vendidos: " + e.getMessage());
        }
        return lista;
    }

    // 6. RESUMEN GENERAL DE INGRESOS DE LIVE Y TIENDA
    public ArrayList<Object[]> resumenIngresosIntegrados(Date desde, Date hasta) {
        ArrayList<Object[]> lista = new ArrayList<>();
        int cantidadLive = 0, pedidosTienda = 0;
        double ingresosLive = 0, ingresosTienda = 0;
        try {
            for (Object[] venta : ventasPorPeriodo(desde,hasta,0,"TODOS","TOTAL",2)) {
                if (venta[1].equals("LIVE")) {
                    cantidadLive = ((Number)venta[2]).intValue();
                    ingresosLive = ((Number)venta[7]).doubleValue();
                } else {
                    pedidosTienda = ((Number)venta[2]).intValue();
                    ingresosTienda = ((Number)venta[7]).doubleValue();
                }
            }
            lista.add(new Object[]{cantidadLive,ingresosLive,pedidosTienda,ingresosTienda,ingresosLive+ingresosTienda});
        } catch (Exception e) {
            System.out.println("Error al generar resumen integrado: " + e.getMessage());
        }
        return lista;
    }

    // Entregados: 0 = ventas confirmadas; 1 = todos entregados; 2 = tienda entregada y live confirmado.
    public ArrayList<Object[]> ventasPorPeriodo(Date desde, Date hasta, int categoria,
            String canal, String tipo, int entregados) throws SQLException {
        ArrayList<Object[]> lista = new ArrayList<>();
        String periodo = "DATE(v.fecha_hora)";
        if (tipo.equals("SEMANA")) periodo = "YEARWEEK(v.fecha_hora,3)";
        if (tipo.equals("MES")) periodo = "DATE_FORMAT(v.fecha_hora,'%Y-%m')";
        if (tipo.equals("TOTAL")) periodo = "''";
        String sql = "SELECT " + periodo + " AS periodo,v.canal,COUNT(*) AS ventas,"
                + "SUM(d.unidades) AS unidades,SUM(d.subtotal) AS subtotal,"
                + "SUM(d.descuento) AS descuento,SUM(d.productos) AS productos,SUM(v.total) AS cobrado "
                + "FROM ventas v JOIN (SELECT dv.id_venta,SUM(dv.cantidad) AS unidades,"
                + "SUM(dv.cantidad*dv.precio_unitario) AS subtotal,SUM(dv.descuento) AS descuento,"
                + "SUM(dv.subtotal) AS productos FROM detalle_ventas dv "
                + "JOIN productos p ON p.id_producto=dv.id_producto "
                + "WHERE (?=0 OR p.id_categoria=?) GROUP BY dv.id_venta) d ON d.id_venta=v.id_venta "
                + "LEFT JOIN pedidos pe ON pe.id_pedido=v.id_pedido "
                + "WHERE v.estado IN ('CONFIRMADA','Y') AND v.fecha_hora>=? "
                + "AND v.fecha_hora<DATE_ADD(?,INTERVAL 1 DAY) AND (?='TODOS' OR v.canal=?) "
                + "AND (?=0 OR pe.estado='ENTREGADO' OR (?=2 AND v.canal='LIVE')) "
                + "GROUP BY periodo,v.canal ORDER BY periodo,v.canal";
        try (Connection conexion = Conexion.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1,categoria);
            sentencia.setInt(2,categoria);
            sentencia.setDate(3,desde);
            sentencia.setDate(4,hasta);
            sentencia.setString(5,canal);
            sentencia.setString(6,canal);
            sentencia.setInt(7,entregados);
            sentencia.setInt(8,entregados);
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    lista.add(new Object[]{resultado.getObject(1),resultado.getString(2),
                        resultado.getInt(3),resultado.getInt(4),resultado.getDouble(5),
                        resultado.getDouble(6),resultado.getDouble(7),resultado.getDouble(8)});
                }
            }
        }
        return lista;
    }

    public ArrayList<Object[]> productosVendidos(Date desde, Date hasta, int categoria,
            String canal, boolean menos, int limite) throws SQLException {
        ArrayList<Object[]> lista = new ArrayList<>();
        String sql = "SELECT p.id_producto,p.codigo,p.nombre,COALESCE(s.unidades,0),COALESCE(s.importe,0) "
                + "FROM productos p LEFT JOIN (SELECT d.id_producto,SUM(d.cantidad) AS unidades,"
                + "SUM(d.subtotal) AS importe FROM ventas v JOIN detalle_ventas d ON d.id_venta=v.id_venta "
                + "WHERE v.estado IN ('CONFIRMADA','Y') AND v.fecha_hora>=? "
                + "AND v.fecha_hora<DATE_ADD(?,INTERVAL 1 DAY) AND (?='TODOS' OR v.canal=?) "
                + "GROUP BY d.id_producto) s ON s.id_producto=p.id_producto "
                + "WHERE p.activo=1 AND (?=0 OR p.id_categoria=?) "
                + (limite>0 ? "AND COALESCE(s.unidades,0)>0 " : "")
                + "ORDER BY COALESCE(s.unidades,0) " + (menos ? "ASC" : "DESC") + ",p.nombre"
                + (limite>0 ? " LIMIT " + limite : "");
        try (Connection conexion = Conexion.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setDate(1,desde);
            sentencia.setDate(2,hasta);
            sentencia.setString(3,canal);
            sentencia.setString(4,canal);
            sentencia.setInt(5,categoria);
            sentencia.setInt(6,categoria);
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    lista.add(new Object[]{resultado.getInt(1),resultado.getString(2),
                        resultado.getString(3),resultado.getInt(4),resultado.getDouble(5)});
                }
            }
        }
        return lista;
    }
}
