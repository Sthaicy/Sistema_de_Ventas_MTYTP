/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package Admin;

import javax.swing.table.DefaultTableModel;
import dba.Mysql;
import java.sql.Array.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import javax.swing.JOptionPane;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
/**
 *
 * @author NEW
 */
public class AdminUsuarios extends javax.swing.JFrame {
    DefaultTableModel model;
    Connection conn;
    Statement sent; 
    private int admin;
    private int idUsuarioSeleccionado = -1;
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(AdminUsuarios.class.getName());

    /**
     * Creates new form AdminUsuarios
     */
    public AdminUsuarios(int admin) {
        initComponents();
        conn = Mysql.getConnection();
        this.admin = admin;

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        model = new DefaultTableModel(new String[]{
            "ID", "Usuario", "Nombres",
            "Apellidos", "Correo", "Rol", "Estado"
        }, 0);
        
        jTable1.setModel(model);
        jTable1.getSelectionModel().addListSelectionListener(e -> {
        if (!e.getValueIsAdjusting()) {
            cargarDatosSeleccionados();
            }
        }       );
        cargarUsuarios();
        cargarRoles();
        
    }
    private void cargarUsuarios() {
        model.setRowCount(0);

        String sql = "SELECT u.id_usuario, u.nombre_usuario, "
                + "u.nombre, u.apellido, u.correo, "
                + "r.nombre, u.activo "
                + "FROM usuarios u "
                + "INNER JOIN usuario_roles ur "
                + "ON u.id_usuario = ur.id_usuario "
                + "INNER JOIN roles r "
                + "ON ur.id_rol = r.id_rol "
                + "WHERE r.nombre <> 'CLIENTE' "
                + "ORDER BY u.id_usuario";

        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id_usuario"),
                    rs.getString("nombre_usuario"),
                    rs.getString("nombre"),
                    rs.getString("apellido"),
                    rs.getString("correo"),
                    rs.getString("r.nombre"),
                    rs.getBoolean("activo") ? "Activo" : "Inactivo"
                });
            }

        } catch (java.sql.SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Error al cargar los usuarios: " + e.getMessage());
        }
    }
    
    private void cargarRoles() {
        

        String sql = "SELECT nombre FROM roles "
                   + "WHERE nombre <> 'CLIENTE' "
                   + "ORDER BY nombre";

        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                jComboBox2.addItem(rs.getString("nombre"));
            }

        } catch (java.sql.SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Error al cargar los roles: " + e.getMessage());
        }
    }
    
    private boolean validarCampos() {
        String nombre = jTextField1.getText().trim();
        String usuario = jTextField2.getText().trim();
        String correo = jTextField3.getText().trim();
        String apellido = jTextField5.getText().trim();
        char[] password = jPasswordField1.getPassword();

        if (nombre.isEmpty() || apellido.isEmpty()
                || usuario.isEmpty() || correo.isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Todos los campos son obligatorios.");

            return false;
        }
        if (!correo.matches("^[\\w.-]+@[\\w.-]+\\.[A-Za-z]{2,}$")) {

            JOptionPane.showMessageDialog(this,
                    "Ingrese un correo válido.");

            return false;
        }
        if (password.length < 8) {

            JOptionPane.showMessageDialog(this,
                    "La contraseña debe tener al menos 8 caracteres.");

            return false;
        }

        if (jComboBox2.getSelectedItem() == null) {

            JOptionPane.showMessageDialog(this,
                    "Seleccione un rol.");

            return false;
        }
        return true;
    }
    
    private boolean verificarDuplicados() {
        String sql = "SELECT id_usuario FROM usuarios "
                + "WHERE (nombre_usuario = ? OR correo = ?) "
                + "AND id_usuario <> ?";

        try {
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, jTextField2.getText().trim());
            ps.setString(2, jTextField3.getText().trim());
            ps.setInt(3, idUsuarioSeleccionado);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                JOptionPane.showMessageDialog(this,
                        "El nombre de usuario o correo ya está registrado.");
                rs.close();
                ps.close();
                return false;
            }

            rs.close();
            ps.close();

        } catch (java.sql.SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Error al verificar duplicados: " + e.getMessage());
            return false;
        }

        return true;
    }
    private void registrarUsuario() {

        String sqlUsuario = "INSERT INTO usuarios "
                + "(nombre_usuario, password_hash, nombre, apellido, correo, activo) "
                + "VALUES (?, ?, ?, ?, ?, 1)";

        String sqlRol = "INSERT INTO usuario_roles "
                + "(id_usuario, id_rol) VALUES (?, ?)";

        try {
            integracion.Sesion.exigir("ADMINISTRADOR");
            conn.setAutoCommit(false);

            PreparedStatement psUsuario = conn.prepareStatement(
                    sqlUsuario, Statement.RETURN_GENERATED_KEYS);

            psUsuario.setString(1, jTextField2.getText().trim());
            psUsuario.setString(2, generarHash(jPasswordField1.getPassword()));
            psUsuario.setString(3, jTextField1.getText().trim());
            psUsuario.setString(4, jTextField5.getText().trim());
            psUsuario.setString(5, jTextField3.getText().trim());

            psUsuario.executeUpdate();

            ResultSet rs = psUsuario.getGeneratedKeys();
            rs.next();

            int idUsuario = rs.getInt(1);

            PreparedStatement psRol = conn.prepareStatement(sqlRol);

            psRol.setInt(1, idUsuario);
            psRol.setInt(2, obtenerIdRol());

            psRol.executeUpdate();

            integracion.DatosSistema.auditar(conn,"GUARDAR_CUENTA","usuarios",idUsuario,"Administración de cuentas");
            conn.commit();

            JOptionPane.showMessageDialog(this,
                    "Usuario registrado correctamente.");

            cargarUsuarios();

            psRol.close();
            rs.close();
            psUsuario.close();

        } catch (Exception e) {

            try {
                conn.rollback();
            } catch (java.sql.SQLException ex) {
                JOptionPane.showMessageDialog(this,
                        "Error al revertir: " + ex.getMessage());
            }

            JOptionPane.showMessageDialog(this,
                    "Error al registrar: " + e.getMessage());

        } finally {

            try {
                conn.setAutoCommit(true);
            } catch (java.sql.SQLException e) {
                JOptionPane.showMessageDialog(this,
                        "Error en la conexión: " + e.getMessage());
            }
        }
    }
    
    private int obtenerIdRol() throws java.sql.SQLException {

        String sql = "SELECT id_rol FROM roles WHERE nombre = ?";

        PreparedStatement ps = conn.prepareStatement(sql);

        ps.setString(1, jComboBox2.getSelectedItem().toString());

        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            return rs.getInt("id_rol");
        }

        throw new java.sql.SQLException("Rol no encontrado.");
    }
    
    private String generarHash(char[] password)
        throws GeneralSecurityException {

        int iteraciones = 600000;

        byte[] salt = new byte[16];
        SecureRandom random = new SecureRandom();
        random.nextBytes(salt);

        PBEKeySpec spec = new PBEKeySpec(
                password, salt, iteraciones, 256
        );

        SecretKeyFactory factory =
                SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

        byte[] hash = factory.generateSecret(spec).getEncoded();

        spec.clearPassword();

        return "PBKDF2$" + iteraciones + "$"
                + Base64.getEncoder().encodeToString(salt) + "$"
                + Base64.getEncoder().encodeToString(hash);
    }
    private void cargarDatosSeleccionados() {
        int fila = jTable1.getSelectedRow();

        if (fila == -1) {
            return;
        }

        fila = jTable1.convertRowIndexToModel(fila);

        idUsuarioSeleccionado = (int) model.getValueAt(fila, 0);

        jTextField2.setText(model.getValueAt(fila, 1).toString());
        jTextField1.setText(model.getValueAt(fila, 2).toString());
        jTextField5.setText(model.getValueAt(fila, 3).toString());
        jTextField3.setText(model.getValueAt(fila, 4).toString());

        jComboBox2.setSelectedItem(model.getValueAt(fila, 5));

        jPasswordField1.setText("");
    }
    
    
    private void actualizarUsuario() {
        char[] password = jPasswordField1.getPassword();
        boolean cambiarPassword = password.length > 0;

        String sqlUsuario = "UPDATE usuarios SET "
                + "nombre_usuario = ?, "
                + "nombre = ?, "
                + "apellido = ?, "
                + "correo = ?";

        if (cambiarPassword) {
            sqlUsuario += ", password_hash = ?";
        }

        sqlUsuario += " WHERE id_usuario = ?";

        String sqlEliminar = "DELETE FROM usuario_roles "
                + "WHERE id_usuario = ?";

        String sqlRol = "INSERT INTO usuario_roles "
                + "(id_usuario, id_rol) VALUES (?, ?)";

        try {
            int idRol = obtenerIdRol();

            integracion.Sesion.exigir("ADMINISTRADOR");
            conn.setAutoCommit(false);

            PreparedStatement psUsuario = conn.prepareStatement(sqlUsuario);

            psUsuario.setString(1, jTextField2.getText().trim());
            psUsuario.setString(2, jTextField1.getText().trim());
            psUsuario.setString(3, jTextField5.getText().trim());
            psUsuario.setString(4, jTextField3.getText().trim());

            if (cambiarPassword) {
                psUsuario.setString(5, generarHash(password));
                psUsuario.setInt(6, idUsuarioSeleccionado);
            } else {
                psUsuario.setInt(5, idUsuarioSeleccionado);
            }

            psUsuario.executeUpdate();

            PreparedStatement psEliminar = conn.prepareStatement(sqlEliminar);
            psEliminar.setInt(1, idUsuarioSeleccionado);
            psEliminar.executeUpdate();

            PreparedStatement psRol = conn.prepareStatement(sqlRol);
            psRol.setInt(1, idUsuarioSeleccionado);
            psRol.setInt(2, idRol);
            psRol.executeUpdate();

            integracion.DatosSistema.auditar(conn,"GUARDAR_CUENTA","usuarios",idUsuarioSeleccionado,"Administración de cuentas");
            conn.commit();

            psUsuario.close();
            psEliminar.close();
            psRol.close();

            JOptionPane.showMessageDialog(this,
                    "Usuario actualizado correctamente.");

            cargarUsuarios();
            limpiarCampos();

        } catch (Exception e) {
            try {
                conn.rollback();
            } catch (java.sql.SQLException ex) {
                JOptionPane.showMessageDialog(this,
                        "Error al revertir los cambios: " + ex.getMessage());
            }

            JOptionPane.showMessageDialog(this,
                    "Error al actualizar el usuario: " + e.getMessage());

        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (java.sql.SQLException e) {
                JOptionPane.showMessageDialog(this,
                        "Error en la conexión: " + e.getMessage());
            }
        }
    }

    
    private boolean validarCamposEdicion() {
        String nombre = jTextField1.getText().trim();
        String usuario = jTextField2.getText().trim();
        String correo = jTextField3.getText().trim();
        String apellido = jTextField5.getText().trim();

        if (nombre.isEmpty() || apellido.isEmpty()
                || usuario.isEmpty() || correo.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Todos los campos son obligatorios.");
            return false;
        }

        if (!correo.matches("^[\\w.-]+@[\\w.-]+\\.[A-Za-z]{2,}$")) {
            JOptionPane.showMessageDialog(this,
                    "Ingrese un correo válido.");
            return false;
        }
         char[] password = jPasswordField1.getPassword();

        if (password.length > 0 && password.length < 8) {
            JOptionPane.showMessageDialog(this,
                    "La contraseña debe tener al menos 8 caracteres.");
            return false;
        }
        return true;
    }
    
    private void limpiarCampos() {
        jTextField1.setText("");
        jTextField2.setText("");
        jTextField3.setText("");
        jTextField5.setText("");
        jPasswordField1.setText("");

        jComboBox2.setSelectedIndex(-1);

        jTable1.clearSelection();

        idUsuarioSeleccionado = -1;
    }
    
    private void desactivarUsuario() {
        if (idUsuarioSeleccionado == -1) {
            JOptionPane.showMessageDialog(this,
                    "Seleccione un usuario de la tabla.");
            return;
        }

        if (idUsuarioSeleccionado == admin) {
            JOptionPane.showMessageDialog(this,
                    "No puede desactivar su propia cuenta.");
            return;
        }

        int fila = jTable1.getSelectedRow();
        fila = jTable1.convertRowIndexToModel(fila);

        String estado = model.getValueAt(fila, 6).toString();

        if (estado.equals("Inactivo")) {
            JOptionPane.showMessageDialog(this,
                    "Este usuario ya se encuentra desactivado.");
            return;
        }

        int confirmacion = JOptionPane.showConfirmDialog(this,
                "¿Está seguro de desactivar este usuario?",
                "Confirmar desactivación",
                JOptionPane.YES_NO_OPTION);

        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "UPDATE usuarios SET activo = 0 "
                + "WHERE id_usuario = ?";

        try {
            integracion.Sesion.exigir("ADMINISTRADOR");
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, idUsuarioSeleccionado);
            ps.executeUpdate();
            integracion.DatosSistema.auditar(conn,"ESTADO_CUENTA","usuarios",idUsuarioSeleccionado,"Activación o desactivación");
            ps.close();

            JOptionPane.showMessageDialog(this,
                    "Usuario desactivado correctamente.");

            cargarUsuarios();
            limpiarCampos();

        } catch (java.sql.SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Error al desactivar el usuario: " + e.getMessage());
        }
    }
    
    private void activarUsuario() {
        if (idUsuarioSeleccionado == -1) {
            JOptionPane.showMessageDialog(this,
                    "Seleccione un usuario de la tabla.");
            return;
        }

        int fila = jTable1.getSelectedRow();
        fila = jTable1.convertRowIndexToModel(fila);

        String estado = model.getValueAt(fila, 6).toString();

        if (estado.equals("Activo")) {
            JOptionPane.showMessageDialog(this,
                    "Este usuario ya se encuentra activo.");
            return;
        }

        int confirmacion = JOptionPane.showConfirmDialog(this,
                "¿Está seguro de activar este usuario?",
                "Confirmar activación",
                JOptionPane.YES_NO_OPTION);

        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "UPDATE usuarios SET activo = 1 "
                + "WHERE id_usuario = ?";

        try {
            integracion.Sesion.exigir("ADMINISTRADOR");
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setInt(1, idUsuarioSeleccionado);
            ps.executeUpdate();
            integracion.DatosSistema.auditar(conn,"ESTADO_CUENTA","usuarios",idUsuarioSeleccionado,"Activación o desactivación");

            ps.close();

            JOptionPane.showMessageDialog(this,
                    "Usuario activado correctamente.");

            cargarUsuarios();
            limpiarCampos();

        } catch (java.sql.SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Error al activar el usuario: " + e.getMessage());
        }
    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jTextField1 = new javax.swing.JTextField();
        jTextField2 = new javax.swing.JTextField();
        jTextField3 = new javax.swing.JTextField();
        jTextField5 = new javax.swing.JTextField();
        jComboBox2 = new javax.swing.JComboBox<>();
        jButton5 = new javax.swing.JButton();
        jPasswordField1 = new javax.swing.JPasswordField();
        btnVolver = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel1.setText("ADMINISTRACIÓN DE USUARIOS");

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(jTable1);

        jButton1.setText("Crear");
        jButton1.addActionListener(this::jButton1ActionPerformed);

        jButton2.setText("Limpiar");
        jButton2.addActionListener(this::jButton2ActionPerformed);

        jButton3.setText("Editar");
        jButton3.addActionListener(this::jButton3ActionPerformed);

        jButton4.setText("Activar");
        jButton4.addActionListener(this::jButton4ActionPerformed);

        jTextField1.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Nombres:", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 12))); // NOI18N

        jTextField2.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Nombre Usuario:", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 12))); // NOI18N

        jTextField3.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Correo Electronico:", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 12))); // NOI18N

        jTextField5.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Apellidos:", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 12))); // NOI18N

        jComboBox2.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Roles", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 12))); // NOI18N

        jButton5.setText("Desactivar");
        jButton5.addActionListener(this::jButton5ActionPerformed);

        jPasswordField1.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Contraseña:", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 12))); // NOI18N

        btnVolver.setText("Volver al menú");
        btnVolver.addActionListener(this::btnVolverActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(btnVolver)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addComponent(jScrollPane1)
                        .addGroup(layout.createSequentialGroup()
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                                    .addComponent(jButton1)
                                    .addGap(45, 45, 45)
                                    .addComponent(jButton2))
                                .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                    .addComponent(jTextField5, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 170, Short.MAX_VALUE)
                                    .addComponent(jTextField1, javax.swing.GroupLayout.Alignment.LEADING)))
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addGroup(layout.createSequentialGroup()
                                    .addGap(44, 44, 44)
                                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                .addComponent(jTextField3)
                                                .addComponent(jPasswordField1))
                                            .addGap(42, 42, 42)
                                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                                .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, 138, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addComponent(jComboBox2, javax.swing.GroupLayout.PREFERRED_SIZE, 128, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                        .addGroup(layout.createSequentialGroup()
                                            .addComponent(jButton3)
                                            .addGap(44, 44, 44)
                                            .addComponent(jButton4)
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                            .addComponent(jButton5))))
                                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(jLabel1)
                                    .addGap(169, 169, 169))))))
                .addGap(0, 0, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel1)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(30, 30, 30)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jComboBox2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPasswordField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 50, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton2)
                    .addComponent(jButton3)
                    .addComponent(jButton4)
                    .addComponent(jButton1)
                    .addComponent(jButton5))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 239, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnVolver)
                .addGap(12, 12, 12))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
         if (validarCampos() && verificarDuplicados()) {
             registrarUsuario();
           
        }
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        if (idUsuarioSeleccionado == -1) {
            JOptionPane.showMessageDialog(this,
                    "Seleccione un usuario de la tabla.");
            return;
        }
        if (validarCamposEdicion()) {
            if (verificarDuplicados()) {
                actualizarUsuario();
                limpiarCampos();
            }
        }
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton3ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        limpiarCampos();
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton5ActionPerformed
         desactivarUsuario();
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton5ActionPerformed

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
        activarUsuario();
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton4ActionPerformed
    
    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new AdminUsuarios(0).setVisible(true));
    }

    private void btnVolverActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVolverActionPerformed
        dispose();
    }//GEN-LAST:event_btnVolverActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnVolver;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JComboBox<String> jComboBox2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPasswordField jPasswordField1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField2;
    private javax.swing.JTextField jTextField3;
    private javax.swing.JTextField jTextField5;
    // End of variables declaration//GEN-END:variables
}
