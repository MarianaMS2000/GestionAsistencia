package controlador;

import dao.AsistenciaDAO;
import modelo.Asistencia;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ControladorAsistencia {

    private final AsistenciaDAO dao = new AsistenciaDAO();

    // 🔹 Cargar estudiantes
    public void cargarEstudiantesPorCurso(JTable tabla, int idCurso) {
        List<Asistencia> lista = dao.listarEstudiantesPorCurso(idCurso);

        DefaultTableModel modelo = new DefaultTableModel(
                new Object[]{"Documento", "Estudiante", "Presente", "Ausente", "Retraso", "Estado"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return col >= 2 && col <= 4;
            }
        };

        for (Asistencia a : lista) {
            modelo.addRow(new Object[]{a.getDocumento(), a.getNombre(), false, false, false, ""});
        }

        tabla.setModel(modelo);

        tabla.getColumnModel().getColumn(2).setCellRenderer(new vista.ButtonRenderer("Presente", new Color(180, 255, 180)));
        tabla.getColumnModel().getColumn(2).setCellEditor(new vista.ButtonEditor(tabla, "Presente", new Color(180, 255, 180)));
        tabla.getColumnModel().getColumn(3).setCellRenderer(new vista.ButtonRenderer("Ausente", new Color(255, 180, 180)));
        tabla.getColumnModel().getColumn(3).setCellEditor(new vista.ButtonEditor(tabla, "Ausente", new Color(255, 180, 180)));
        tabla.getColumnModel().getColumn(4).setCellRenderer(new vista.ButtonRenderer("Retraso", new Color(255, 230, 150)));
        tabla.getColumnModel().getColumn(4).setCellEditor(new vista.ButtonEditor(tabla, "Retraso", new Color(255, 230, 150)));
    }

    public void guardarAsistencia(JTable tabla, int idMateria, String fecha) {
        dao.registrarAsistenciaDesdeTabla(tabla, idMateria, fecha);
    }

    public List<Asistencia> obtenerAsistencia(int idMateria, String fecha, int idCurso) {
        return dao.listarAsistenciaPorMateriaFechaCurso(idMateria, fecha, idCurso);
    }

    public List<String> listarFechasPorMateria(int idMateria) {
        return dao.listarFechasPorMateria(idMateria);
    }

  
    public DefaultTableModel crearModeloAsistenciaEstandar() {
        return new DefaultTableModel(
                new Object[]{"Documento", "Estudiante", "Presente", "Ausente", "Retraso", "Estado"}, 0
        ) {
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex >= 2 && columnIndex <= 4) {
                    return Boolean.class;
                }
                return String.class;
            }

            @Override
            public boolean isCellEditable(int row, int column) {
                return column >= 2 && column <= 4; 
            }
        };
    }

    public void cargarMateriasDelProfesor(JTable tabla, int idUsuario) {
       
        AsistenciaDAO dao = new AsistenciaDAO();
        dao.cargarMateriasPorProfesor(tabla, idUsuario);
    }

}
