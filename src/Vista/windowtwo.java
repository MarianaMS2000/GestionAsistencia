/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package Vista;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import conexion.conexion_BD;
import controlador.ControladorAsistencia;
import controlador.CursoController;
import controlador.EstudianteControlador;
import controlador.MateriaController;
import dao.AsistenciaDAO;
import dao.MateriaDAO;
import dao.ProfesorDAO;
import java.awt.CardLayout;
import java.awt.Color;
import modelo.Materia;
import javax.swing.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.table.DefaultTableModel;
import modelo.Asistencia;
import modelo.Curso;

/**
 *
 * @author User
 */
public class windowtwo extends javax.swing.JFrame {

    private final int idUsuario;
    MateriaController mc = new MateriaController();
    CursoController cc = new CursoController();
    EstudianteControlador controllerest = new EstudianteControlador();
    ControladorAsistencia controlador = new ControladorAsistencia();
    MateriaDAO dao = new MateriaDAO();
    ProfesorDAO daoc = new ProfesorDAO();
    private final int idProfesor;

    /**
     * Creates new form windowtwo
     * @param idUsuario
     */
    public windowtwo(int idUsuario) {
        initComponents(); // primero crea los labels
        this.idUsuario = idUsuario;

        setLocationRelativeTo(null);

        // Cargar imagen
        Icon iclogo = new ImageIcon(
                new ImageIcon(getClass().getResource("/Imagenes/PROFEE.png"))
                        .getImage().getScaledInstance(imagen2.getWidth(), imagen2.getHeight(), java.awt.Image.SCALE_SMOOTH)
        );
        imagen2.setIcon(iclogo);
        contentPanel2.setLayout(new CardLayout()); 
        contentPanel2.add(Estudiantes2, "Estudiantes2");
        contentPanel2.add(Materias2, "Materias2");
        contentPanel2.add(Asistencia, "Asistencia");
        
        cargarNombreProfesor(idUsuario);
        cargarCursosProfesor(idUsuario);
        cargarMateriasProfesor(idUsuario);
        cargarMateriasProfesorcb(idUsuario);
        this.idProfesor = daoc.obtenerIdProfesorPorUsuario(idUsuario);
        daoc.cargarCursosPorProfesor(cb_curso_est, idProfesor);
        daoc.cargarCursosPorProfesor(cb_curso1, idProfesor); // panel Registrar
        daoc.cargarCursosPorProfesor(cb_curso2, idProfesor); // panel Ver

        if (cb_materia_ver.getItemCount() > 0) {
            Materia materia = (Materia) cb_materia_ver.getSelectedItem();
            cargarFechas(materia.getIdMateria());
        }
        DefaultTableModel modelo = crearModeloAsistencia();
        tb_asistencia.setModel(modelo);

        tb_asistencia.getColumnModel().getColumn(2).setCellRenderer(new vista.ButtonRenderer("Presente", new Color(180, 255, 180)));
        tb_asistencia.getColumnModel().getColumn(2).setCellEditor(new vista.ButtonEditor(tb_asistencia, "Presente", new Color(180, 255, 180)));

        tb_asistencia.getColumnModel().getColumn(3).setCellRenderer(new vista.ButtonRenderer("Ausente", new Color(255, 180, 180)));
        tb_asistencia.getColumnModel().getColumn(3).setCellEditor(new vista.ButtonEditor(tb_asistencia, "Ausente", new Color(255, 180, 180)));

        tb_asistencia.getColumnModel().getColumn(4).setCellRenderer(new vista.ButtonRenderer("Retraso", new Color(255, 230, 150)));
        tb_asistencia.getColumnModel().getColumn(4).setCellEditor(new vista.ButtonEditor(tb_asistencia, "Retraso", new Color(255, 230, 150)));

        tb_asistencia.setEnabled(false);
        tf_fecha.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void update() {
                String texto = tf_fecha.getText().trim();
                tb_asistencia.setEnabled(!texto.isEmpty()); // habilita si hay texto
            }

            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                update();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                update();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                update();
            }
        });

    }

    public boolean validarFechaISO(String fecha) {
        if (fecha == null) {
            return false;
        }
        try {
           
            LocalDate.parse(fecha, DateTimeFormatter.ISO_LOCAL_DATE);
            return true;
        } catch (DateTimeParseException ex) {
            return false;
        }
    }

    private void mostrarPanel(String nombre) {
        CardLayout cl = (CardLayout) contentPanel2.getLayout();
        cl.show(contentPanel2, nombre);
    }

    private void cargarNombreProfesor(int idUsuario) {
        try {
            try (Connection con = conexion_BD.conectar()) {
                PreparedStatement ps = con.prepareStatement(
                        "SELECT nombre FROM Profesor WHERE id_usuario = ?"
                );
                ps.setInt(1, idUsuario);
                ResultSet rs = ps.executeQuery();
                
                if (rs.next()) {
                    String nombre = rs.getString("nombre");
                    Nombre_profe.setText("Bienvenid@, " + nombre);
                } else {
                    Nombre_profe.setText("Profesor no encontrado");
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar nombre: " + e.getMessage());
        }
    }

    private void cargarCursosProfesor(int idUsuario) {
        List<Object[]> lista = cc.obtenerCursosPorUsuario(idUsuario);

        DefaultTableModel curso = new DefaultTableModel(
                new String[]{"Grado", "Grupo", "Salón"}, 0
        );

        for (Object[] fila : lista) {
            curso.addRow(fila);
        }

        tb_cursos.setModel(curso);
    }

    private void cargarMateriasProfesor(int idUsuario) {
        List<Object[]> lista = mc.obtenerMateriasPorUsuario(idUsuario);

        DefaultTableModel modeloma = new DefaultTableModel(
                new String[]{"ID", "Materia", "Grado", "Grupo"}, 0
        );

        for (Object[] fila : lista) {
            modeloma.addRow(fila);
        }

        tb_materias_m.setModel(modeloma);
    }

    private void cargarMateriasProfesorcb(int idUsuario) {
        List<Materia> materias = dao.listarMateriasPorProfesor(idUsuario);

        cb_materia_ver.removeAllItems();
        cb_materia_registrar.removeAllItems();

        for (Materia m : materias) {
            cb_materia_ver.addItem(m);
            cb_materia_registrar.addItem(m);
        }

        System.out.println("Materias cargadas para el usuario " + idUsuario
                + " → " + materias.size() + " materias encontradas");
    }

    private void cargarFechas(int idMateria) {
        cb_fecha.removeAllItems(); 

        if (idMateria <= 0) {
            cb_fecha.addItem("No hay registros");
            cb_fecha.setEnabled(false);
            return;
        }

        List<String> fechas = controlador.listarFechasPorMateria(idMateria);

        if (fechas == null || fechas.isEmpty()) {
            cb_fecha.addItem("No hay registros");
            cb_fecha.setEnabled(false); 
        } else {
            for (String f : fechas) {
                cb_fecha.addItem(f);
            }
            cb_fecha.setEnabled(true); 
        }
    }

    private DefaultTableModel crearModeloAsistencia() {
        DefaultTableModel modelo = new DefaultTableModel(
                new Object[]{"Documento", "Estudiante", "Presente", "Ausente", "Retraso", "Estado"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column >= 2 && column <= 4;
            }
        };
        return modelo;
    }

    public static void mostrarAsistenciaGuardada(JTable tabla, List<Asistencia> lista) {
        DefaultTableModel modelo = new DefaultTableModel(
                new Object[]{"Documento", "Estudiante", "Presente", "Ausente", "Retraso", "Estado"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (Asistencia a : lista) {
            boolean pres = "Presente".equalsIgnoreCase(a.getEstado());
            boolean aus = "Ausente".equalsIgnoreCase(a.getEstado());
            boolean ret = "Retraso".equalsIgnoreCase(a.getEstado());

            modelo.addRow(new Object[]{
                a.getDocumento(),
                a.getNombre(),
                pres, aus, ret,
                a.getEstado()
            });
        }

        tabla.setModel(modelo);

        tabla.getColumnModel().getColumn(2).setCellRenderer(new vista.ButtonRenderer("Presente", new Color(180, 255, 180)));
        tabla.getColumnModel().getColumn(3).setCellRenderer(new vista.ButtonRenderer("Ausente", new Color(255, 180, 180)));
        tabla.getColumnModel().getColumn(4).setCellRenderer(new vista.ButtonRenderer("Retraso", new Color(255, 230, 150)));
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        Nombre_profe = new javax.swing.JLabel();
        cerrar_sesion = new javax.swing.JLabel();
        materiasprofe = new javax.swing.JLabel();
        estud_profe = new javax.swing.JLabel();
        asistenc_profe = new javax.swing.JLabel();
        contentPanel2 = new javax.swing.JPanel();
        Estudiantes2 = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tb_estudiantesprofe = new javax.swing.JTable();
        jLabel3 = new javax.swing.JLabel();
        bt_filtrares = new javax.swing.JButton();
        jLabel7 = new javax.swing.JLabel();
        cb_curso_est = new javax.swing.JComboBox<>();
        Materias2 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tb_cursos = new javax.swing.JTable();
        jScrollPane4 = new javax.swing.JScrollPane();
        tb_materias_m = new javax.swing.JTable();
        Asistencia = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        cb_fecha = new javax.swing.JComboBox<>();
        jScrollPane3 = new javax.swing.JScrollPane();
        tb_asistencia = new javax.swing.JTable();
        bt_guardar_asis = new javax.swing.JButton();
        bt_ver_asis = new javax.swing.JButton();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        tf_fecha = new javax.swing.JTextField();
        cb_materia_registrar = new javax.swing.JComboBox<>();
        cb_materia_ver = new javax.swing.JComboBox<>();
        cb_curso1 = new javax.swing.JComboBox<>();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        cb_curso2 = new javax.swing.JComboBox<>();
        imagen2 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        Nombre_profe.setFont(new java.awt.Font("Yu Gothic UI", 1, 24)); // NOI18N
        getContentPane().add(Nombre_profe, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 210, 290, 100));

        cerrar_sesion.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                cerrar_sesionMouseClicked(evt);
            }
        });
        getContentPane().add(cerrar_sesion, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 700, 290, 40));

        materiasprofe.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                materiasprofeMouseClicked(evt);
            }
        });
        getContentPane().add(materiasprofe, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 340, 300, 80));

        estud_profe.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                estud_profeMouseClicked(evt);
            }
        });
        getContentPane().add(estud_profe, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 440, 300, 80));

        asistenc_profe.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                asistenc_profeMouseClicked(evt);
            }
        });
        getContentPane().add(asistenc_profe, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 540, 300, 100));

        contentPanel2.setLayout(new java.awt.CardLayout());

        tb_estudiantesprofe.setModel(new javax.swing.table.DefaultTableModel(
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
        tb_estudiantesprofe.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tb_estudiantesprofeMouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(tb_estudiantesprofe);

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel3.setText("Curso:");

        bt_filtrares.setText("Filtrar");
        bt_filtrares.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                bt_filtraresActionPerformed(evt);
            }
        });

        jLabel7.setFont(new java.awt.Font("Yu Gothic UI", 1, 36)); // NOI18N
        jLabel7.setText("ESTUDIANTES");

        cb_curso_est.setModel(new javax.swing.DefaultComboBoxModel<>(new Curso[] { }));
        cb_curso_est.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cb_curso_estActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout Estudiantes2Layout = new javax.swing.GroupLayout(Estudiantes2);
        Estudiantes2.setLayout(Estudiantes2Layout);
        Estudiantes2Layout.setHorizontalGroup(
            Estudiantes2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, Estudiantes2Layout.createSequentialGroup()
                .addGap(41, 41, 41)
                .addGroup(Estudiantes2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(Estudiantes2Layout.createSequentialGroup()
                        .addComponent(jLabel3)
                        .addGap(18, 18, 18)
                        .addComponent(cb_curso_est, javax.swing.GroupLayout.PREFERRED_SIZE, 204, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, Estudiantes2Layout.createSequentialGroup()
                        .addComponent(bt_filtrares, javax.swing.GroupLayout.PREFERRED_SIZE, 218, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(25, 25, 25)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 23, Short.MAX_VALUE)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 384, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(28, 28, 28))
            .addGroup(Estudiantes2Layout.createSequentialGroup()
                .addGap(237, 237, 237)
                .addComponent(jLabel7)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        Estudiantes2Layout.setVerticalGroup(
            Estudiantes2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, Estudiantes2Layout.createSequentialGroup()
                .addContainerGap(15, Short.MAX_VALUE)
                .addComponent(jLabel7)
                .addGap(18, 18, 18)
                .addGroup(Estudiantes2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(Estudiantes2Layout.createSequentialGroup()
                        .addGroup(Estudiantes2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel3)
                            .addComponent(cb_curso_est, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(32, 32, 32)
                        .addComponent(bt_filtrares))
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 375, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(56, 56, 56))
        );

        contentPanel2.add(Estudiantes2, "card2");

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel2.setText("Querido docente estas son sus materias y cursos acargo:");

        tb_cursos.setBackground(new java.awt.Color(255, 255, 204));
        tb_cursos.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        tb_cursos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null},
                {null},
                {null},
                {null}
            },
            new String [] {
                "Cursos"
            }
        ));
        jScrollPane1.setViewportView(tb_cursos);

        tb_materias_m.setBackground(new java.awt.Color(255, 255, 204));
        tb_materias_m.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        tb_materias_m.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null},
                {null},
                {null},
                {null}
            },
            new String [] {
                "Materias"
            }
        ));
        jScrollPane4.setViewportView(tb_materias_m);

        javax.swing.GroupLayout Materias2Layout = new javax.swing.GroupLayout(Materias2);
        Materias2.setLayout(Materias2Layout);
        Materias2Layout.setHorizontalGroup(
            Materias2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, Materias2Layout.createSequentialGroup()
                .addContainerGap(57, Short.MAX_VALUE)
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 638, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(45, 45, 45))
            .addGroup(Materias2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 300, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                .addContainerGap())
        );
        Materias2Layout.setVerticalGroup(
            Materias2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(Materias2Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 62, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(Materias2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 373, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 373, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(42, Short.MAX_VALUE))
        );

        contentPanel2.add(Materias2, "card3");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        jLabel4.setText("Registrar asistencia");

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel5.setText("Seleccionar materia:");

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel6.setText("Fecha:");

        cb_fecha.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cb_fecha.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cb_fechaActionPerformed(evt);
            }
        });

        tb_asistencia.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Estudiante", "Presente ", "Ausente", "Retraso"
            }
        ));
        jScrollPane3.setViewportView(tb_asistencia);

        bt_guardar_asis.setText("Guardar asistencia");
        bt_guardar_asis.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                bt_guardar_asisActionPerformed(evt);
            }
        });

        bt_ver_asis.setText("Ver asistencia");
        bt_ver_asis.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                bt_ver_asisActionPerformed(evt);
            }
        });

        jLabel8.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel8.setText("Seleccionar materia:");

        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel9.setText("Fecha:");

        cb_materia_registrar.setModel(new javax.swing.DefaultComboBoxModel<>(new Materia[] { }));
        cb_materia_registrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cb_materia_registrarActionPerformed(evt);
            }
        });

        cb_materia_ver.setModel(new javax.swing.DefaultComboBoxModel<>(new Materia[] { }));
        cb_materia_ver.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cb_materia_verActionPerformed(evt);
            }
        });

        cb_curso1.setModel(new javax.swing.DefaultComboBoxModel<>(new Curso[] { }));
        cb_curso1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cb_curso1ActionPerformed(evt);
            }
        });

        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel10.setText("Curso:");

        jLabel11.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel11.setText("Curso:");

        cb_curso2.setModel(new javax.swing.DefaultComboBoxModel<>(new Curso[] { }));
        cb_curso2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cb_curso2ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout AsistenciaLayout = new javax.swing.GroupLayout(Asistencia);
        Asistencia.setLayout(AsistenciaLayout);
        AsistenciaLayout.setHorizontalGroup(
            AsistenciaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(AsistenciaLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(AsistenciaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(AsistenciaLayout.createSequentialGroup()
                        .addComponent(jLabel5)
                        .addGap(12, 12, 12)
                        .addComponent(cb_materia_ver, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, AsistenciaLayout.createSequentialGroup()
                        .addComponent(jLabel11)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(cb_curso2, javax.swing.GroupLayout.PREFERRED_SIZE, 204, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, AsistenciaLayout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addGroup(AsistenciaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(cb_curso1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 204, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cb_fecha, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 222, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(AsistenciaLayout.createSequentialGroup()
                        .addGroup(AsistenciaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(AsistenciaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(bt_guardar_asis, javax.swing.GroupLayout.PREFERRED_SIZE, 274, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGroup(AsistenciaLayout.createSequentialGroup()
                                    .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 47, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(tf_fecha))
                                .addComponent(jLabel10)
                                .addGroup(AsistenciaLayout.createSequentialGroup()
                                    .addComponent(jLabel8)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(cb_materia_registrar, javax.swing.GroupLayout.PREFERRED_SIZE, 134, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 47, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(bt_ver_asis, javax.swing.GroupLayout.PREFERRED_SIZE, 274, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addGroup(AsistenciaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(AsistenciaLayout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 434, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, AsistenciaLayout.createSequentialGroup()
                        .addGap(113, 113, 113)
                        .addComponent(jLabel4)
                        .addGap(88, 88, 88))))
        );
        AsistenciaLayout.setVerticalGroup(
            AsistenciaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(AsistenciaLayout.createSequentialGroup()
                .addGap(47, 47, 47)
                .addComponent(jLabel4)
                .addGap(18, 18, 18)
                .addGroup(AsistenciaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(AsistenciaLayout.createSequentialGroup()
                        .addGroup(AsistenciaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(cb_curso2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel11))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(AsistenciaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(cb_materia_ver, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel5))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(AsistenciaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel6)
                            .addComponent(cb_fecha, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(bt_ver_asis)
                        .addGap(44, 44, 44)
                        .addGroup(AsistenciaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel10)
                            .addComponent(cb_curso1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(AsistenciaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel8)
                            .addComponent(cb_materia_registrar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(AsistenciaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel9)
                            .addComponent(tf_fecha, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addComponent(bt_guardar_asis))
                    .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 389, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(18, Short.MAX_VALUE))
        );

        contentPanel2.add(Asistencia, "card4");

        getContentPane().add(contentPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(350, 250, 740, 510));

        imagen2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagenes/PROFEE.png"))); // NOI18N
        imagen2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                imagen2MouseClicked(evt);
            }
        });
        getContentPane().add(imagen2, new org.netbeans.lib.awtextra.AbsoluteConstraints(6, 6, -1, -1));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void materiasprofeMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_materiasprofeMouseClicked
        mostrarPanel("Materias2");
    }//GEN-LAST:event_materiasprofeMouseClicked

    private void estud_profeMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_estud_profeMouseClicked
        mostrarPanel("Estudiantes2");

    }//GEN-LAST:event_estud_profeMouseClicked

    private void asistenc_profeMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_asistenc_profeMouseClicked
        mostrarPanel("Asistencia");
    }//GEN-LAST:event_asistenc_profeMouseClicked

    private void cerrar_sesionMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_cerrar_sesionMouseClicked
        int confirmar = JOptionPane.showConfirmDialog(
                this,
                "¿Deseas cerrar sesión?",
                "Cerrar sesión",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmar == JOptionPane.YES_OPTION) {
            this.dispose();
            new window().setVisible(true);
        }

    }//GEN-LAST:event_cerrar_sesionMouseClicked

    private void imagen2MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_imagen2MouseClicked

    }//GEN-LAST:event_imagen2MouseClicked

    private void tb_estudiantesprofeMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tb_estudiantesprofeMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_tb_estudiantesprofeMouseClicked

    private void bt_filtraresActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bt_filtraresActionPerformed
        // TODO add your handling code here:
        Curso cursoSeleccionado = (Curso) cb_curso_est.getSelectedItem();
        if (cursoSeleccionado != null) {
            controllerest.mostrarEstudiantesPorCursoYProfesor(tb_estudiantesprofe, cursoSeleccionado.getIdCurso(), idUsuario);
        } else {
            JOptionPane.showMessageDialog(this, "Selecciona un curso válido.");
        }
    }//GEN-LAST:event_bt_filtraresActionPerformed

    private void cb_curso_estActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cb_curso_estActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cb_curso_estActionPerformed

    private void cb_fechaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cb_fechaActionPerformed
        // TODO add your handling code here:

    }//GEN-LAST:event_cb_fechaActionPerformed

    private void cb_materia_registrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cb_materia_registrarActionPerformed

    }//GEN-LAST:event_cb_materia_registrarActionPerformed

    private void cb_materia_verActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cb_materia_verActionPerformed
        Materia m = (Materia) cb_materia_ver.getSelectedItem();
        cb_fecha.removeAllItems();

        if (m != null) {
            ControladorAsistencia ca = new ControladorAsistencia();
            for (String fecha : ca.listarFechasPorMateria(m.getIdMateria())) {
                cb_fecha.addItem(fecha);
            }
        }

    }//GEN-LAST:event_cb_materia_verActionPerformed

    private void bt_ver_asisActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bt_ver_asisActionPerformed
        try {
            Curso curso = (Curso) cb_curso2.getSelectedItem();
            Materia materia = (Materia) cb_materia_ver.getSelectedItem();
            String fecha = (String) cb_fecha.getSelectedItem();

            if (curso == null || materia == null || fecha == null) {
                JOptionPane.showMessageDialog(this, "Selecciona curso, materia y fecha.");
                return;
            }

            List<Asistencia> lista = controlador.obtenerAsistencia(materia.getIdMateria(), fecha, curso.getIdCurso());
            mostrarAsistenciaGuardada(tb_asistencia, lista);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al ver asistencia: " + e.getMessage());
        }

    }//GEN-LAST:event_bt_ver_asisActionPerformed

    private void bt_guardar_asisActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bt_guardar_asisActionPerformed
        try {
            Curso curso = (Curso) cb_curso1.getSelectedItem();
            Materia materia = (Materia) cb_materia_registrar.getSelectedItem();
            String fecha = tf_fecha.getText().trim();

            if (curso == null || materia == null) {
                JOptionPane.showMessageDialog(this, "Selecciona curso y materia.");
                return;
            }
            if (fecha.isEmpty() || !validarFechaISO(fecha)) {
                JOptionPane.showMessageDialog(this, "Ingresa fecha válida (YYYY-MM-DD).");
                return;
            }

            DefaultTableModel model = (DefaultTableModel) tb_asistencia.getModel();
            int filas = model.getRowCount();
            if (filas == 0) {
                JOptionPane.showMessageDialog(this, "No hay estudiantes cargados para registrar asistencia.");
                return;
            }

            if (tb_asistencia.isEditing()) {
                tb_asistencia.getCellEditor().stopCellEditing();
            }

            for (int i = 0; i < filas; i++) {
                Object estado = model.getValueAt(i, 5);
                boolean boPres = Boolean.TRUE.equals(model.getValueAt(i, 2));
                boolean boAus = Boolean.TRUE.equals(model.getValueAt(i, 3));
                boolean boRet = Boolean.TRUE.equals(model.getValueAt(i, 4));
                int count = (boPres ? 1 : 0) + (boAus ? 1 : 0) + (boRet ? 1 : 0);
                if (count == 0 || estado == null || estado.toString().trim().isEmpty()) {
                    String doc = String.valueOf(model.getValueAt(i, 0));
                    JOptionPane.showMessageDialog(this, "Debes marcar asistencia para el estudiante con documento: " + doc,
                            "Advertencia", JOptionPane.WARNING_MESSAGE);
                    return; 
                }
            }

            boolean todoOk = AsistenciaDAO.registrarAsistenciaDesdeTabla(tb_asistencia, materia.getIdMateria(), fecha);

            if (todoOk) {
                JOptionPane.showMessageDialog(this, "Asistencia registrada correctamente para la fecha: " + fecha);
                cb_fecha.setEnabled(true); 
            } else {
                JOptionPane.showMessageDialog(this, "Ocurrió un error al registrar la asistencia.");
            }

            tf_fecha.setText("");
            tb_asistencia.setEnabled(false);

            ControladorAsistencia ca = new ControladorAsistencia();
            cb_fecha.removeAllItems();
            for (String f : ca.listarFechasPorMateria(materia.getIdMateria())) {
                cb_fecha.addItem(f);
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al guardar: " + ex.getMessage());
            ex.printStackTrace();
        }


    }//GEN-LAST:event_bt_guardar_asisActionPerformed

    private void cb_curso1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cb_curso1ActionPerformed
        // TODO add your handling code here:
        Curso curso = (Curso) cb_curso1.getSelectedItem();
        if (curso == null) {
            cb_materia_registrar.removeAllItems();
            tb_asistencia.setModel(new DefaultTableModel());
            return;
        }

        int idCurso = curso.getIdCurso();

        MateriaDAO mdao = new MateriaDAO();
        mdao.cargarMateriasPorCursoYProfesor(cb_materia_registrar, idCurso, idProfesor);

        ControladorAsistencia ca = new ControladorAsistencia();
        ca.cargarEstudiantesPorCurso(tb_asistencia, idCurso);
        tb_asistencia.setEnabled(false);

    }//GEN-LAST:event_cb_curso1ActionPerformed

    private void cb_curso2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cb_curso2ActionPerformed
        // TODO add your handling code here:
        Curso curso = (Curso) cb_curso2.getSelectedItem();
        if (curso == null) {
            cb_materia_ver.removeAllItems();
            cb_fecha.removeAllItems();
            tb_asistencia.setModel(new DefaultTableModel());
            return;
        }

        int idCurso = curso.getIdCurso();
        MateriaDAO mdao = new MateriaDAO();
        mdao.cargarMateriasPorCursoYProfesor(cb_materia_ver, idCurso, idProfesor);
    }//GEN-LAST:event_cb_curso2ActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel Asistencia;
    private javax.swing.JPanel Estudiantes2;
    private javax.swing.JPanel Materias2;
    private javax.swing.JLabel Nombre_profe;
    private javax.swing.JLabel asistenc_profe;
    private javax.swing.JButton bt_filtrares;
    private javax.swing.JButton bt_guardar_asis;
    private javax.swing.JButton bt_ver_asis;
    private javax.swing.JComboBox<Curso> cb_curso1;
    private javax.swing.JComboBox<Curso> cb_curso2;
    private javax.swing.JComboBox<Curso> cb_curso_est;
    private javax.swing.JComboBox<String> cb_fecha;
    private javax.swing.JComboBox<Materia> cb_materia_registrar;
    private javax.swing.JComboBox<Materia> cb_materia_ver;
    private javax.swing.JLabel cerrar_sesion;
    private javax.swing.JPanel contentPanel2;
    private javax.swing.JLabel estud_profe;
    private javax.swing.JLabel imagen2;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JLabel materiasprofe;
    private javax.swing.JTable tb_asistencia;
    private javax.swing.JTable tb_cursos;
    private javax.swing.JTable tb_estudiantesprofe;
    private javax.swing.JTable tb_materias_m;
    private javax.swing.JTextField tf_fecha;
    // End of variables declaration//GEN-END:variables
}
