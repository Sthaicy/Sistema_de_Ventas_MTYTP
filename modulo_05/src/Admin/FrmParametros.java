package Admin;

public class FrmParametros extends javax.swing.JFrame {

    public FrmParametros() { initComponents(); setLocationRelativeTo(null); cargarActionPerformed(null); }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        btnEditar = new javax.swing.JButton();
        btnEditar.setText("Editar punto u horario seleccionado");
        btnEditar.addActionListener(this::btnEditarActionPerformed);
        lblTitulo = new javax.swing.JLabel();
        lblTitulo.setText("Parámetros, puntos y horarios de entrega. Seleccione un parámetro para modificarlo.");
        btnCargar = new javax.swing.JButton();
        btnCargar.setText("Consultar parámetros");
        btnCargar.addActionListener(this::cargarActionPerformed);
        tabla = new javax.swing.JTable();
        scrolltabla = new javax.swing.JScrollPane();
        scrolltabla.setViewportView(tabla);
        btnGuardar = new javax.swing.JButton();
        btnGuardar.setText("Cambiar valor del parámetro seleccionado");
        btnGuardar.addActionListener(this::guardarActionPerformed);
        btnPunto = new javax.swing.JButton();
        btnPunto.setText("Registrar punto de entrega");
        btnPunto.addActionListener(this::puntoActionPerformed);
        btnHorario = new javax.swing.JButton();
        btnHorario.setText("Registrar horario de entrega");
        btnHorario.addActionListener(this::horarioActionPerformed);
        btnVer = new javax.swing.JButton();
        btnVer.setText("Consultar puntos y horarios");
        btnVer.addActionListener(this::verActionPerformed);
        btnVolver = new javax.swing.JButton();
        btnVolver.setText("Volver al menú");
        btnVolver.addActionListener(this::volverActionPerformed);
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Parámetros y entregas");
        lblTitulo.setFont(new java.awt.Font("Segoe UI", 0, 14));
        btnCargar.setFont(new java.awt.Font("Segoe UI", 0, 14));
        btnGuardar.setFont(new java.awt.Font("Segoe UI", 0, 14));
        btnPunto.setFont(new java.awt.Font("Segoe UI", 0, 14));
        btnHorario.setFont(new java.awt.Font("Segoe UI", 0, 14));
        btnVer.setFont(new java.awt.Font("Segoe UI", 0, 14));
        btnVolver.setFont(new java.awt.Font("Segoe UI", 0, 14));
        btnEditar.setFont(new java.awt.Font("Segoe UI", 0, 14));
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblTitulo, 0, 820, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnCargar, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10)
                        .addComponent(btnVer, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(scrolltabla, 0, 820, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnGuardar, javax.swing.GroupLayout.PREFERRED_SIZE, 350, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10)
                        .addComponent(btnEditar, javax.swing.GroupLayout.PREFERRED_SIZE, 320, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnPunto, javax.swing.GroupLayout.PREFERRED_SIZE, 270, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10)
                        .addComponent(btnHorario, javax.swing.GroupLayout.PREFERRED_SIZE, 270, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(btnVolver, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18)));
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(18)
                .addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnCargar, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnVer, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10)
                .addComponent(scrolltabla, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnGuardar, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnEditar, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnPunto, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnHorario, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10)
                .addComponent(btnVolver, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10)
                .addGap(8)));
        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void cargarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cargarActionPerformed
        try {
            integracion.Sesion.exigir("ADMINISTRADOR");
            try (java.sql.Connection cn=integracion.ConexionSistema.conectar(); java.sql.Statement ps=cn.createStatement(); java.sql.ResultSet rs=ps.executeQuery("SELECT id_parametro,nombre,valor,descripcion FROM parametros_sistema WHERE activo=1")) { tabla.setModel(dao.ReporteDAO.tabla(rs)); }
        } catch (Exception e) { javax.swing.JOptionPane.showMessageDialog(this,e.getMessage()); }
    }//GEN-LAST:event_cargarActionPerformed
    private void guardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_guardarActionPerformed
        try {
            integracion.Sesion.exigir("ADMINISTRADOR");
            int fila=tabla.getSelectedRow();
            if (fila<0 || !tabla.getColumnName(0).equals("id_parametro")) throw new Exception("Consulte y seleccione un parámetro.");
            String valor=javax.swing.JOptionPane.showInputDialog(this,"Nuevo valor",tabla.getValueAt(fila,2)); if (valor==null) return;
            double numero=Double.parseDouble(valor.trim());
            if (!Double.isFinite(numero) || numero<0 || (!tabla.getValueAt(fila,1).equals("COSTO_ENVIO") && (numero<1 || numero!=(int)numero))) throw new Exception("Ingrese un valor válido. Los tiempos deben ser enteros positivos.");
            int id=((Number)tabla.getValueAt(fila,0)).intValue();
            try (java.sql.Connection cn=integracion.ConexionSistema.conectar(); java.sql.PreparedStatement ps=cn.prepareStatement("UPDATE parametros_sistema SET valor=? WHERE id_parametro=?")) {
                ps.setString(1,valor.trim()); ps.setInt(2,id); ps.executeUpdate(); integracion.DatosSistema.auditar(cn,"PARAMETRO","parametros_sistema",id,valor);
            }
            cargarActionPerformed(null);
        } catch (Exception e) { javax.swing.JOptionPane.showMessageDialog(this,e.getMessage()); }
    }//GEN-LAST:event_guardarActionPerformed
    private void puntoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_puntoActionPerformed
        try {
            integracion.Sesion.exigir("ADMINISTRADOR");
            String nombre=javax.swing.JOptionPane.showInputDialog(this,"Nombre del punto"); if (nombre==null || nombre.trim().isEmpty()) return;
            String direccion=javax.swing.JOptionPane.showInputDialog(this,"Dirección"); if (direccion==null || direccion.trim().isEmpty()) return;
            try (java.sql.Connection cn=integracion.ConexionSistema.conectar(); java.sql.PreparedStatement ps=cn.prepareStatement("INSERT INTO puntos_entrega(nombre,direccion) VALUES (?,?)",java.sql.Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1,nombre.trim()); ps.setString(2,direccion.trim()); ps.executeUpdate(); integracion.DatosSistema.auditar(cn,"CREAR","puntos_entrega",integracion.DatosSistema.clave(ps),nombre);
            }
            verActionPerformed(null);
        } catch (Exception e) { javax.swing.JOptionPane.showMessageDialog(this,e.getMessage()); }
    }//GEN-LAST:event_puntoActionPerformed
    private void horarioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_horarioActionPerformed
        try {
            integracion.Sesion.exigir("ADMINISTRADOR");
            String punto=javax.swing.JOptionPane.showInputDialog(this,"ID del punto (consulte la lista)"); if (punto==null) return;
            String fecha=javax.swing.JOptionPane.showInputDialog(this,"Fecha AAAA-MM-DD"); if (fecha==null) return;
            String inicio=javax.swing.JOptionPane.showInputDialog(this,"Hora inicial HH:MM"); if (inicio==null) return;
            String fin=javax.swing.JOptionPane.showInputDialog(this,"Hora final HH:MM"); if (fin==null) return;
            String cupos=javax.swing.JOptionPane.showInputDialog(this,"Capacidad de pedidos"); if (cupos==null) return;
            java.time.LocalDate dia=java.time.LocalDate.parse(fecha);
            java.time.LocalTime desde=java.time.LocalTime.parse(inicio),hasta=java.time.LocalTime.parse(fin);
            if (!hasta.isAfter(desde) || !dia.atTime(desde).isAfter(java.time.LocalDateTime.now()) || Integer.parseInt(cupos)<1) throw new Exception("El horario debe ser futuro, con horas y capacidad válidas.");
            try (java.sql.Connection cn=integracion.ConexionSistema.conectar(); java.sql.PreparedStatement ps=cn.prepareStatement("INSERT INTO horarios_entrega(id_punto,dia,hora_inicio,hora_fin,capacidad) VALUES (?,?,?,?,?)",java.sql.Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1,Integer.parseInt(punto)); ps.setDate(2,java.sql.Date.valueOf(dia)); ps.setTime(3,java.sql.Time.valueOf(desde)); ps.setTime(4,java.sql.Time.valueOf(hasta)); ps.setInt(5,Integer.parseInt(cupos)); ps.executeUpdate(); integracion.DatosSistema.auditar(cn,"CREAR","horarios_entrega",integracion.DatosSistema.clave(ps),fecha);
            }
            verActionPerformed(null);
        } catch (Exception e) { javax.swing.JOptionPane.showMessageDialog(this,e.getMessage()); }
    }//GEN-LAST:event_horarioActionPerformed
    private void verActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_verActionPerformed
        try {
            integracion.Sesion.exigir("ADMINISTRADOR");
            try (java.sql.Connection cn=integracion.ConexionSistema.conectar(); java.sql.Statement ps=cn.createStatement(); java.sql.ResultSet rs=ps.executeQuery("SELECT p.id_punto,p.nombre,p.direccion,h.id_horario,h.dia,h.hora_inicio,h.hora_fin,h.capacidad FROM puntos_entrega p LEFT JOIN horarios_entrega h ON h.id_punto=p.id_punto ORDER BY p.id_punto,h.dia")) { tabla.setModel(dao.ReporteDAO.tabla(rs)); }
        } catch (Exception e) { javax.swing.JOptionPane.showMessageDialog(this,e.getMessage()); }
    }//GEN-LAST:event_verActionPerformed
    private void volverActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_volverActionPerformed
        dispose();
    }//GEN-LAST:event_volverActionPerformed

    private void btnEditarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditarActionPerformed
        try {
            integracion.Sesion.exigir("ADMINISTRADOR");
            int fila=tabla.getSelectedRow();
            if (fila<0 || !tabla.getColumnName(0).equals("id_punto")) throw new Exception("Consulte puntos y horarios y seleccione una fila.");
            Object opcion=javax.swing.JOptionPane.showInputDialog(this,"¿Qué desea editar?","Catálogos",javax.swing.JOptionPane.QUESTION_MESSAGE,null,new String[]{"Punto","Horario"},"Punto");
            if (opcion==null) return;
            try (java.sql.Connection cn=integracion.ConexionSistema.conectar()) {
                if (opcion.equals("Punto")) {
                    String nombre=javax.swing.JOptionPane.showInputDialog(this,"Nombre",tabla.getValueAt(fila,1)); if (nombre==null || nombre.trim().isEmpty()) return;
                    String direccion=javax.swing.JOptionPane.showInputDialog(this,"Dirección",tabla.getValueAt(fila,2)); if (direccion==null || direccion.trim().isEmpty()) return;
                    int id=((Number)tabla.getValueAt(fila,0)).intValue();
                    try (java.sql.PreparedStatement ps=cn.prepareStatement("UPDATE puntos_entrega SET nombre=?,direccion=? WHERE id_punto=?")) {
                        ps.setString(1,nombre.trim()); ps.setString(2,direccion.trim()); ps.setInt(3,id); ps.executeUpdate();
                    }
                    integracion.DatosSistema.auditar(cn,"MODIFICAR","puntos_entrega",id,nombre);
                } else {
                    if (tabla.getValueAt(fila,3)==null) throw new Exception("La fila no tiene horario.");
                    int id=((Number)tabla.getValueAt(fila,3)).intValue();
                    String cupos=javax.swing.JOptionPane.showInputDialog(this,"Nueva capacidad del horario",tabla.getValueAt(fila,7)); if (cupos==null) return;
                    int capacidad=Integer.parseInt(cupos); if (capacidad<1) throw new Exception("La capacidad debe ser positiva.");
                    try (java.sql.PreparedStatement ps=cn.prepareStatement("UPDATE horarios_entrega SET capacidad=? WHERE id_horario=?")) { ps.setInt(1,capacidad); ps.setInt(2,id); ps.executeUpdate(); }
                    integracion.DatosSistema.auditar(cn,"MODIFICAR","horarios_entrega",id,"Capacidad "+capacidad);
                }
            }
            verActionPerformed(null);
        } catch (Exception e) { javax.swing.JOptionPane.showMessageDialog(this,e.getMessage()); }
    }//GEN-LAST:event_btnEditarActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JButton btnCargar;
    private javax.swing.JTable tabla;
    private javax.swing.JScrollPane scrolltabla;
    private javax.swing.JButton btnGuardar;
    private javax.swing.JButton btnPunto;
    private javax.swing.JButton btnHorario;
    private javax.swing.JButton btnVer;
    private javax.swing.JButton btnVolver;
    private javax.swing.JButton btnEditar;
    // End of variables declaration//GEN-END:variables
}
