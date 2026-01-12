package controlador;

import conexion.conexion_BD;
import dao.EstudianteDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import modelo.Estudiante;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import modelo.Curso;
import modelo.Materia;

public class EstudianteControlador {

    private final EstudianteDAO dao = new EstudianteDAO();

    public boolean existeDocumento(int documento) {
        String sql = "SELECT COUNT(*) FROM Estudiantes WHERE documento = ?";
        try (Connection con = conexion_BD.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, documento);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al verificar documento: " + e.getMessage());
        }
        return false;
    }

 
    public void registrarEstudiante(JTextField tf_documento, JTextField tf_nombre, JTextField tf_apellido, JComboBox cb_curso, JTable tb_estudiantes) {
     
        if (tf_documento.getText().trim().isEmpty()
                || tf_nombre.getText().trim().isEmpty()
                || tf_apellido.getText().trim().isEmpty()
                || cb_curso.getSelectedItem() == null) {

            JOptionPane.showMessageDialog(null, "Todos los campos son obligatorios.");
            return;
        }

        try {
            String textoDoc = tf_documento.getText().trim();
            if (!textoDoc.matches("\\d+")) {
                JOptionPane.showMessageDialog(null, "El documento debe contener solo números.");
                return;
            }

            int documento = Integer.parseInt(textoDoc);
            String nombre = tf_nombre.getText().trim();
            String apellido = tf_apellido.getText().trim();
            Curso cursoSeleccionado = (Curso) cb_curso.getSelectedItem();
            if (cursoSeleccionado == null) {
                JOptionPane.showMessageDialog(null, "Debe seleccionar un curso válido.");
                return;
            }
            int idCurso = cursoSeleccionado.getIdCurso();

           
            if (existeDocumento(documento)) {
                JOptionPane.showMessageDialog(null, "El documento " + documento + " ya está registrado.");
                return;
            }

         
            Estudiante e = new Estudiante();
            e.setDocumento(documento);
            e.setNombre(nombre);
            e.setApellido(apellido);

            dao.registrarEstudiante(e, idCurso);
            dao.cargarEstudiantes(tb_estudiantes); 

            
            tf_documento.setText("");
            tf_nombre.setText("");
            tf_apellido.setText("");
            cb_curso.setSelectedIndex(-1);

            JOptionPane.showMessageDialog(null, "Estudiante registrado correctamente.");

        } catch (NumberFormatException ex) {

            ex.printStackTrace(); 
            JOptionPane.showMessageDialog(null, "El documento debe ser un número válido. Valor ingresado: " + tf_documento.getText());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, "Error al registrar estudiante: " + ex.getMessage());
        }
    }

    
    public void mostrarEstudiantes(JTable tb_estudiantes) {
        dao.cargarEstudiantes(tb_estudiantes);
    }

    public void actualizarEstudiante(
            JTable tb_estudiantes,
            JTextField tf_id,
            JTextField tf_nombre,
            JTextField tf_apellido,
            JComboBox<Curso> cb_curso,
            JComboBox<Materia> cb_materia) {

        int fila = tb_estudiantes.getSelectedRow();

        if (fila >= 0) {

            int documento = Integer.parseInt(tb_estudiantes.getValueAt(fila, 0).toString());
            String nombre = tf_nombre.getText().trim();
            String apellido = tf_apellido.getText().trim();

            Estudiante e = new Estudiante();
            e.setDocumento(documento);
            e.setNombre(nombre);
            e.setApellido(apellido);

          
            Materia materiaSeleccionada = (Materia) cb_materia.getSelectedItem();
            Curso cursoSeleccionado = (Curso) cb_curso.getSelectedItem();          
            dao.actualizarEstudiante(e, cursoSeleccionado, materiaSeleccionada);

            dao.cargarEstudiantes(tb_estudiantes);

        } else {
            JOptionPane.showMessageDialog(null, "seleccione un estudiante para actualizar");
        }
    }


    public void inactivarEstudiante(JTable tb_estudiantes) {
        int fila = tb_estudiantes.getSelectedRow();
        if (fila >= 0) {
            try {
                int documento = Integer.parseInt(tb_estudiantes.getValueAt(fila, 0).toString());
                dao.inactivarEstudiante(documento);
                dao.cargarEstudiantes(tb_estudiantes);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null, "Documento inválido.");
            }
        } else {
            JOptionPane.showMessageDialog(null, "Seleccione un estudiante para inactivar");
        }
    }


    public void cargarCursos(JComboBox<Curso> cb_curso) {
        dao.cargarCursos(cb_curso);
    }

    public void cargarMaterias(JComboBox<Materia> cb_materia) {
        dao.cargarMaterias(cb_materia);
    }


    public void tablaClickCargarCampos(JTable tb_estudiantes, JTextField tf_documento, JTextField tf_nombre, JTextField tf_apellido) {
        int fila = tb_estudiantes.getSelectedRow();
        if (fila != -1) {
            tf_documento.setText(tb_estudiantes.getValueAt(fila, 0).toString());
            tf_nombre.setText(tb_estudiantes.getValueAt(fila, 1).toString());
            tf_apellido.setText(tb_estudiantes.getValueAt(fila, 2).toString());
        }
    }

    public void mostrarEstudiantesPorCursoYProfesor(JTable tabla, int idCurso, int idUsuario) {
        DefaultTableModel modelo = new DefaultTableModel();
        modelo.addColumn("Documento");
        modelo.addColumn("Nombre");
        modelo.addColumn("Apellido");

        EstudianteDAO dao = new EstudianteDAO();
        List<Object[]> lista = dao.listarEstudiantesPorCurso(idCurso, idUsuario);

        for (Object[] fila : lista) {
            modelo.addRow(fila);
        }

        tabla.setModel(modelo);
    }

}
