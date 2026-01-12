package controlador;

import dao.CursoDAO;
import java.util.List;
import modelo.Curso;
import javax.swing.*;

public class CursoController {

    private CursoDAO dao = new CursoDAO();

    public void registrarCurso(JTextField tf_grado, JTextField tf_grupo, JTextField tf_salon, JTextField tf_cupos, JTable tb_cursos) {
        try {
            Curso c = new Curso();
            c.setGrado(Integer.parseInt(tf_grado.getText()));
            c.setGrupo(tf_grupo.getText());
            c.setSalon(tf_salon.getText());
            c.setCupos(Integer.parseInt(tf_cupos.getText()));

            dao.registrarCurso(c);
            dao.listarCursos(tb_cursos);

            tf_grado.setText("");
            tf_grupo.setText("");
            tf_salon.setText("");
            tf_cupos.setText("");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error al registrar curso: " + e.getMessage());
        }
    }

    public void actualizarCurso(JTable tb_cursos, JTextField tf_grado, JTextField tf_grupo, JTextField tf_salon, JTextField tf_cupos) {
        int fila = tb_cursos.getSelectedRow();
        if (fila >= 0) {
            Curso c = new Curso();
            c.setIdCurso(Integer.parseInt(tb_cursos.getValueAt(fila, 0).toString()));
            c.setGrado(Integer.parseInt(tf_grado.getText()));
            c.setGrupo(tf_grupo.getText());
            c.setSalon(tf_salon.getText());
            c.setCupos(Integer.parseInt(tf_cupos.getText()));

            dao.actualizarCurso(c);
            dao.listarCursos(tb_cursos);
        } else {
            JOptionPane.showMessageDialog(null, "Seleccione un curso para actualizar");
        }
    }

    public void eliminarCurso(JTable tb_cursos) {
        int fila = tb_cursos.getSelectedRow();
        if (fila >= 0) {
            int id = Integer.parseInt(tb_cursos.getValueAt(fila, 0).toString());
            dao.inactivarCurso(id);
            dao.listarCursos(tb_cursos);
        } else {
            JOptionPane.showMessageDialog(null, "Seleccione un curso para eliminar");
        }
    }

    public void mostrarCursos(JTable tb_cursos) {
        dao.listarCursos(tb_cursos);
    }

    public void clickTabla(JTable tb_cursos, JTextField tf_grado, JTextField tf_grupo, JTextField tf_salon, JTextField tf_cupos) {
        int fila = tb_cursos.getSelectedRow();
        if (fila != -1) {
            tf_grado.setText(tb_cursos.getValueAt(fila, 1).toString());
            tf_grupo.setText(tb_cursos.getValueAt(fila, 2).toString());
            tf_salon.setText(tb_cursos.getValueAt(fila, 3).toString());
            tf_cupos.setText(tb_cursos.getValueAt(fila, 4).toString());
        }
    }

    public List<Object[]> obtenerCursosPorUsuario(int idUsuario) {
        return dao.listarCursosPorUsuario(idUsuario);
    }
}
