package integracion;

import java.sql.*;
import javax.swing.JComboBox;

public class Catalogos {
    public static void cargar(JComboBox<String> lista,String sql) {
        lista.removeAllItems();
        try (Connection cn=ConexionSistema.conectar(); Statement ps=cn.createStatement(); ResultSet rs=ps.executeQuery(sql)) {
            while (rs.next()) lista.addItem(rs.getInt(1)+" - "+rs.getString(2));
        } catch (Exception e) {
            javax.swing.JOptionPane.showMessageDialog(lista,e.getMessage());
        }
    }
    public static int id(JComboBox<String> lista) {
        if (lista.getSelectedItem()==null) throw new IllegalArgumentException("No hay registros disponibles para seleccionar.");
        return Integer.parseInt(lista.getSelectedItem().toString().split(" - ")[0]);
    }
    public static void seleccionar(JComboBox<String> lista,int id) {
        for (int i=0;i<lista.getItemCount();i++) if (lista.getItemAt(i).startsWith(id+" - ")) {
            lista.setSelectedIndex(i);
            return;
        }
    }
}
