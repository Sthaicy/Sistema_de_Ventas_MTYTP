package TiendaVirtual;

public class FrmPedidos extends javax.swing.JFrame {

    public FrmPedidos() { initComponents(); setLocationRelativeTo(null); actualizarActionPerformed(null); }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        lblNombre = new javax.swing.JLabel("Nombre:");
        lblCI = new javax.swing.JLabel("CI:");
        lblTitulo = new javax.swing.JLabel();
        lblTitulo.setText("Pedidos de tienda y lives. Seleccione una fila para avanzar o cancelar.");
        btnActualizar = new javax.swing.JButton();
        btnActualizar.setText("Actualizar pedidos");
        btnActualizar.addActionListener(this::actualizarActionPerformed);
        tabla = new javax.swing.JTable();
        scrolltabla = new javax.swing.JScrollPane();
        scrolltabla.setViewportView(tabla);
        lblRetiro = new javax.swing.JLabel();
        lblRetiro.setText("Para registrar el retiro: nombre y CI de quien recoge.");
        txtNombre = new javax.swing.JTextField();
        txtNombre.setToolTipText("Nombre de la persona que retira");
        txtNombre.setText("");
        txtCI = new javax.swing.JTextField();
        txtCI.setToolTipText("CI de la persona que retira");
        txtCI.setText("");
        btnAvanzar = new javax.swing.JButton();
        btnAvanzar.setText("Avanzar al siguiente estado");
        btnAvanzar.addActionListener(this::avanzarActionPerformed);
        btnCancelar = new javax.swing.JButton();
        btnCancelar.setText("Cancelar pedido y devolver stock");
        btnCancelar.addActionListener(this::cancelarActionPerformed);
        btnHistorial = new javax.swing.JButton();
        btnHistorial.setText("Ver historial de estados");
        btnHistorial.addActionListener(this::historialActionPerformed);
        btnVolver = new javax.swing.JButton();
        btnVolver.setText("Volver al menú");
        btnVolver.addActionListener(this::volverActionPerformed);
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Gestión de pedidos");
        lblTitulo.setFont(new java.awt.Font("Segoe UI", 0, 14));
        btnActualizar.setFont(new java.awt.Font("Segoe UI", 0, 14));
        lblRetiro.setFont(new java.awt.Font("Segoe UI", 0, 14));
        txtNombre.setFont(new java.awt.Font("Segoe UI", 0, 14));
        txtCI.setFont(new java.awt.Font("Segoe UI", 0, 14));
        btnAvanzar.setFont(new java.awt.Font("Segoe UI", 0, 14));
        btnCancelar.setFont(new java.awt.Font("Segoe UI", 0, 14));
        btnHistorial.setFont(new java.awt.Font("Segoe UI", 0, 14));
        btnVolver.setFont(new java.awt.Font("Segoe UI", 0, 14));
        lblNombre.setFont(new java.awt.Font("Segoe UI", 0, 14));
        lblCI.setFont(new java.awt.Font("Segoe UI", 0, 14));
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblTitulo, 0, 820, Short.MAX_VALUE)
                    .addComponent(btnActualizar, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(scrolltabla, 0, 820, Short.MAX_VALUE)
                    .addComponent(lblRetiro, 0, 820, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblNombre, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10)
                        .addComponent(txtNombre, javax.swing.GroupLayout.PREFERRED_SIZE, 280, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10)
                        .addComponent(lblCI, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10)
                        .addComponent(txtCI, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnAvanzar, javax.swing.GroupLayout.PREFERRED_SIZE, 240, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10)
                        .addComponent(btnCancelar, javax.swing.GroupLayout.PREFERRED_SIZE, 270, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnHistorial, javax.swing.GroupLayout.PREFERRED_SIZE, 240, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10)
                        .addComponent(btnVolver, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(18)));
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(18)
                .addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10)
                .addComponent(btnActualizar, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10)
                .addComponent(scrolltabla, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10)
                .addComponent(lblRetiro, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblNombre, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtNombre, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblCI, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtCI, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnAvanzar, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCancelar, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnHistorial, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnVolver, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10)
                .addGap(8)));
        pack();
    }// </editor-fold>//GEN-END:initComponents

    private int seleccionado() throws Exception {
        int fila=tabla.getSelectedRow(); if (fila<0) throw new Exception("Seleccione un pedido.");
        return ((Number)tabla.getValueAt(fila,0)).intValue();
    }
    private void actualizarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_actualizarActionPerformed
        try { tabla.setModel(integracion.ServicioPedidos.listar()); }
        catch (Exception e) { javax.swing.JOptionPane.showMessageDialog(this,e.getMessage()); }
    }//GEN-LAST:event_actualizarActionPerformed
    private void avanzarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_avanzarActionPerformed
        try { integracion.ServicioPedidos.cambiar(seleccionado(),false,txtNombre.getText().trim(),txtCI.getText().trim()); actualizarActionPerformed(null); }
        catch (Exception e) { javax.swing.JOptionPane.showMessageDialog(this,e.getMessage()); }
    }//GEN-LAST:event_avanzarActionPerformed
    private void cancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cancelarActionPerformed
        try {
            int pedido=seleccionado();
            if (javax.swing.JOptionPane.showConfirmDialog(this,"¿Cancelar el pedido y reponer sus productos?","Cancelar",javax.swing.JOptionPane.YES_NO_OPTION)!=javax.swing.JOptionPane.YES_OPTION) return;
            integracion.ServicioPedidos.cambiar(pedido,true,"",""); actualizarActionPerformed(null);
        } catch (Exception e) { javax.swing.JOptionPane.showMessageDialog(this,e.getMessage()); }
    }//GEN-LAST:event_cancelarActionPerformed
    private void historialActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_historialActionPerformed
        try { javax.swing.JTable estados=new javax.swing.JTable(integracion.ServicioPedidos.historial(seleccionado())); javax.swing.JOptionPane.showMessageDialog(this,new javax.swing.JScrollPane(estados),"Historial",javax.swing.JOptionPane.INFORMATION_MESSAGE); }
        catch (Exception e) { javax.swing.JOptionPane.showMessageDialog(this,e.getMessage()); }
    }//GEN-LAST:event_historialActionPerformed
    private void volverActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_volverActionPerformed
        dispose();
    }//GEN-LAST:event_volverActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblNombre;
    private javax.swing.JLabel lblCI;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JButton btnActualizar;
    private javax.swing.JTable tabla;
    private javax.swing.JScrollPane scrolltabla;
    private javax.swing.JLabel lblRetiro;
    private javax.swing.JTextField txtNombre;
    private javax.swing.JTextField txtCI;
    private javax.swing.JButton btnAvanzar;
    private javax.swing.JButton btnCancelar;
    private javax.swing.JButton btnHistorial;
    private javax.swing.JButton btnVolver;
    // End of variables declaration//GEN-END:variables
}
