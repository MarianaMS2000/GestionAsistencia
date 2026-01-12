package controlador;

import dao.CursoDAO;
import dao.CursoMateriaDAO;
import dao.MateriaDAO;
import java.util.List;
import modelo.Materia;
import javax.swing.*;
import modelo.Curso;
import modelo.Profesor;

public class MateriaController {

    static MateriaDAO dao = new MateriaDAO();
    static CursoDAO dao2 = new CursoDAO();

    public static void registrarMateria(JTextField tf_nombre_mate, JComboBox cb_profe, JComboBox cb_curso, JTable tb_materias, JComboBox cb_materia) {
        try {
            Materia m = new Materia();
            m.setNombre(tf_nombre_mate.getText());
            
            Profesor profesor = (Profesor) cb_profe.getSelectedItem();
          
            if (profesor == null) {
                JOptionPane.showMessageDialog(null, "Debes seleccionar un profesor.");
                return;
            }
            m.setIdProfesor(profesor.getIdProfesor());

            Curso curso = (Curso) cb_curso.getSelectedItem();
            if (curso == null) {
                JOptionPane.showMessageDialog(null, "Debes seleccionar un curso.");
                return;
            }

        
            int idMateria = dao.registrarMateria(m);

            if (idMateria != -1) {
                CursoMateriaDAO daoCM = new CursoMateriaDAO();
                daoCM.asignarMateriaACurso(curso.getIdCurso(), m.getIdProfesor(), idMateria);
                JOptionPane.showMessageDialog(null, "Materia asignada correctamente al curso.");
            }

            listar(tb_materias);
            tb_materias.revalidate();
            tb_materias.repaint();

            EstudianteControlador ec = new EstudianteControlador();
            ec.cargarMaterias(cb_materia);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error al registrar materia: " + e.getMessage());
        }
    }

    public void actualizar(int idMateria, String nombre, int idProfesor) {
        if (idMateria <= 0) {
            JOptionPane.showMessageDialog(null, "Selecciona una materia válida");
            return;
        }
        Materia m = new Materia();
        m.setIdMateria(idMateria);
        m.setNombre(nombre);
        m.setIdProfesor(idProfesor);
        dao.actualizarMateria(m);
    }

    public void inactivar(int idMateria) {
        if (idMateria <= 0) {
            JOptionPane.showMessageDialog(null, "Selecciona una materia válida");
            return;
        }
        dao.eliminarMateria(idMateria);
    }

    public static void listar(JTable tabla) {
        dao.cargarMaterias(tabla);
    }

    public void llenarComboProfesores(JComboBox<Profesor> combo) {
        dao.cargarProfesores(combo);
    }

    public void cargarCursos(JComboBox<Curso> cb_curso_materia) {
        dao2.cargarCursos(cb_curso_materia);
    }

    public List<Object[]> obtenerMateriasPorUsuario(int idUsuario) {
        return dao.listarMateriasPorUsuario(idUsuario);
    }
}
