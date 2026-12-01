package Admin;

public class FrmAuditoria extends javax.swing.JFrame {

    public FrmAuditoria() { initComponents(); setLocationRelativeTo(null); actualizarActionPerformed(null); }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        lblTitulo = new javax.swing.JLabel();
        lblTitulo.setText("Bitácora de solo lectura. Últimas 500 acciones.");
        tabla = new javax.swing.JTable();
        scrolltabla = new javax.swing.JScrollPane();
        scrolltabla.setViewportView(tabla);
        btnActualizar = new javax.swing.JButton();
        btnActualizar.setText("Actualizar");
        btnActualizar.addActionListener(this::actualizarActionPerformed);
        btnVolver = new javax.swing.JButton();
        btnVolver.setText("Volver al menú");
        btnVolver.addActionListener(this::volverActionPerformed);
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Bitácora de auditoría");
        lblTitulo.setFont(new java.awt.Font("Segoe UI", 0, 14));
        btnActualizar.setFont(new java.awt.Font("Segoe UI", 0, 14));
        btnVolver.setFont(new java.awt.Font("Segoe UI", 0, 14));
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblTitulo, 0, 820, Short.MAX_VALUE)
                    .addComponent(scrolltabla, 0, 820, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnActualizar, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10)
                        .addComponent(btnVolver, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(18)));
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(18)
                .addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10)
                .addComponent(scrolltabla, javax.swing.GroupLayout.PREFERRED_SIZE, 300, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnActualizar, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnVolver, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10)
                .addGap(8)));
        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void actualizarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_actualizarActionPerformed
        try {
            integracion.Sesion.exigir("ADMINISTRADOR");
            try (java.sql.Connection cn=integracion.ConexionSistema.conectar(); java.sql.Statement ps=cn.createStatement(); java.sql.ResultSet rs=ps.executeQuery("SELECT a.fecha_hora,u.nombre_usuario,a.accion,a.tabla_afectada,a.id_registro,a.descripcion FROM auditoria a JOIN usuarios u ON u.id_usuario=a.id_usuario ORDER BY a.id_auditoria DESC LIMIT 500")) { tabla.setModel(dao.ReporteDAO.tabla(rs)); }
        } catch (Exception e) { javax.swing.JOptionPane.showMessageDialog(this,e.getMessage()); }
    }//GEN-LAST:event_actualizarActionPerformed
    private void volverActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_volverActionPerformed
        dispose();
    }//GEN-LAST:event_volverActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JTable tabla;
    private javax.swing.JScrollPane scrolltabla;
    private javax.swing.JButton btnActualizar;
    private javax.swing.JButton btnVolver;
    // End of variables declaration//GEN-END:variables
}
