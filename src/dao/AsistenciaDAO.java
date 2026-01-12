package dao;

import conexion.conexion_BD;
import modelo.Asistencia;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.*;
import java.util.*;

public class AsistenciaDAO {

    
    public List<Asistencia> listarEstudiantesPorCurso(int idCurso) {
        List<Asistencia> lista = new ArrayList<>();
        String sql = """
            SELECT e.documento, CONCAT(e.nombre, ' ', e.apellido) AS nombre
            FROM Curso_estudiante ce
            JOIN Estudiantes e ON ce.documento = e.documento
            WHERE ce.id_curso = ? AND ce.estado='Activo' AND e.estado='Activo'
            ORDER BY e.nombre
        """;
        try (Connection con = conexion_BD.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idCurso);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Asistencia a = new Asistencia();
                a.setDocumento(rs.getInt("documento"));
                a.setNombre(rs.getString("nombre"));
                lista.add(a);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error listando estudiantes: " + e.getMessage());
        }
        return lista;
    }


    public static boolean registrarAsistenciaDesdeTabla(JTable tabla, int idMateria, String fechaISO) {
        if (tabla.isEditing()) {
            tabla.getCellEditor().stopCellEditing();
        }

        if (fechaISO == null || fechaISO.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Debes ingresar una fecha válida (YYYY-MM-DD).");
            return false;
        }
        if (!fechaISO.matches("\\d{4}-\\d{2}-\\d{2}")) {
            JOptionPane.showMessageDialog(null, "Formato de fecha inválido. Usa: YYYY-MM-DD");
            return false;
        }

        DefaultTableModel model = (DefaultTableModel) tabla.getModel();
        if (model.getColumnCount() < 6) {
            JOptionPane.showMessageDialog(null, "El modelo de la tabla debe tener 6 columnas (Documento, Estudiante, Presente, Ausente, Retraso, Estado).");
            return false;
        }

        int filas = model.getRowCount();
        if (filas == 0) {
            JOptionPane.showMessageDialog(null, "No hay estudiantes en la tabla para registrar.");
            return false;
        }

        for (int i = 0; i < filas; i++) {
            boolean presente = Boolean.TRUE.equals(model.getValueAt(i, 2));
            boolean ausente = Boolean.TRUE.equals(model.getValueAt(i, 3));
            boolean retraso = Boolean.TRUE.equals(model.getValueAt(i, 4));
            int count = (presente ? 1 : 0) + (ausente ? 1 : 0) + (retraso ? 1 : 0);

            String doc = String.valueOf(model.getValueAt(i, 0));
            if (count == 0) {
                JOptionPane.showMessageDialog(null, "Debes seleccionar un estado para el estudiante con documento: " + doc);
                return false;
            }
            if (count > 1) {
                JOptionPane.showMessageDialog(null, "Solo puedes seleccionar un estado por estudiante: " + doc);
                return false;
            }
        }

        java.sql.Date sqlDate;
        try {
            sqlDate = java.sql.Date.valueOf(fechaISO);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(null, "Formato de fecha inválido. Usa el formato YYYY-MM-DD.");
            return false;
        }

        String sql = "INSERT INTO Asistencia (documento, id_materia, fecha, estado) VALUES (?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE estado = VALUES(estado)";

        Connection con = null;
        PreparedStatement ps = null;
        List<String> fallaron = new ArrayList<>();

        try {
            con = conexion_BD.conectar();
            con.setAutoCommit(false);
            ps = con.prepareStatement(sql);

            for (int i = 0; i < filas; i++) {
                String documentoStr = String.valueOf(model.getValueAt(i, 0));
                int documento;
                try {
                    documento = Integer.parseInt(documentoStr);
                } catch (NumberFormatException nfe) {
                    fallaron.add(documentoStr);
                    continue;
                }

                String estado;
                if (Boolean.TRUE.equals(model.getValueAt(i, 2))) {
                    estado = "Presente";
                } else if (Boolean.TRUE.equals(model.getValueAt(i, 3))) {
                    estado = "Ausente";
                } else {
                    estado = "Retraso";
                }

                model.setValueAt(estado, i, 5); 

                ps.setInt(1, documento);
                ps.setInt(2, idMateria);
                ps.setDate(3, sqlDate);
                ps.setString(4, estado);
                ps.addBatch();
            }

            ps.executeBatch();
            con.commit();

        } catch (BatchUpdateException bue) {
            try {
                if (con != null) {
                    con.rollback();
                }
            } catch (SQLException ignored) {
            }
            JOptionPane.showMessageDialog(null, "Error al guardar algunas asistencias.");
            return false;

        } catch (SQLException e) {
            try {
                if (con != null) {
                    con.rollback();
                }
            } catch (SQLException ignored) {
            }
            JOptionPane.showMessageDialog(null, "Error al guardar asistencias: " + e.getMessage());
            return false;

        } finally {
            try {
                if (ps != null) {
                    ps.close();
                }
            } catch (SQLException ignored) {
            }
            try {
                if (con != null) {
                    con.setAutoCommit(true);
                    con.close();
                }
            } catch (SQLException ignored) {
            }
        }

        if (!fallaron.isEmpty()) {
            StringBuilder sb = new StringBuilder("No se guardaron las siguientes filas (documentos):\n");
            for (String d : fallaron) {
                sb.append(d).append("\n");
            }
            JOptionPane.showMessageDialog(null, sb.toString());
            return false;
        }

        return true;
    }

    public List<Asistencia> listarAsistenciaPorMateriaFechaCurso(int idMateria, String fecha, int idCurso) {
        List<Asistencia> lista = new ArrayList<>();
        String sql = """
        SELECT e.documento, CONCAT(e.nombre, ' ', e.apellido) AS nombre, a.estado
        FROM Estudiantes e
        INNER JOIN Curso_estudiante ce ON e.documento = ce.documento
        LEFT JOIN Asistencia a ON e.documento = a.documento 
            AND a.id_materia = ? 
            AND a.fecha = ?
        WHERE ce.id_curso = ?
          AND ce.estado = 'Activo'
          AND e.estado = 'Activo'
        ORDER BY e.nombre
    """;

        try (Connection con = conexion_BD.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idMateria);
            ps.setString(2, fecha);
            ps.setInt(3, idCurso);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Asistencia a = new Asistencia();
                a.setDocumento(rs.getInt("documento"));
                a.setNombre(rs.getString("nombre"));
                a.setEstado(rs.getString("estado"));
                lista.add(a);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al listar asistencia: " + e.getMessage());
            e.printStackTrace();
        }
        return lista;
    }

    // 🔹 Fechas registradas
    public List<String> listarFechasPorMateria(int idMateria) {
        List<String> fechas = new ArrayList<>();
        String sql = "SELECT DISTINCT fecha FROM Asistencia WHERE id_materia = ? ORDER BY fecha DESC";
        try (Connection con = conexion_BD.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idMateria);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                fechas.add(rs.getString("fecha"));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al listar fechas: " + e.getMessage());
        }
        return fechas;
    }

   
    public void cargarMateriasPorProfesor(JTable tabla, int idUsuario) {
        DefaultTableModel modelo = new DefaultTableModel();
        modelo.setColumnIdentifiers(new Object[]{"ID", "Materia", "Grado", "Grupo"});

        String sql = """
        SELECT DISTINCT m.id_materia, m.nombre AS materia, c.grado, c.grupo
        FROM Curso_materia cm
        JOIN Materias m ON cm.id_materia = m.id_materia
        JOIN Curso c ON cm.id_curso = c.id_curso
        JOIN Profesor p ON cm.id_profesor = p.id_profesor
        WHERE p.id_usuario = ?
          AND m.estado = 'Activa'
          AND c.estado = 'Activo'
        ORDER BY m.nombre;
    """;

        try (Connection con = conexion_BD.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                modelo.addRow(new Object[]{
                    rs.getInt("id_materia"),
                    rs.getString("materia"),
                    rs.getString("grado"),
                    rs.getString("grupo")
                });
            }
            tabla.setModel(modelo);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error al listar materias del profesor: " + e.getMessage());
        }
    }

}
