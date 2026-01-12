package dao;

import conexion.conexion_BD;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import modelo.Curso;
import modelo.Estudiante;
import modelo.Materia;

public class EstudianteDAO {

   
    public void registrarEstudiante(Estudiante e, int idCurso) {
        try (Connection con = conexion_BD.conectar()) {
            CallableStatement cs = con.prepareCall("{call sp_registrar_estudiante(?, ?, ?, ?)}");
            cs.setInt(1, e.getDocumento());
            cs.setString(2, e.getNombre());
            cs.setString(3, e.getApellido());
            cs.setInt(4, idCurso);
            cs.executeUpdate();
            JOptionPane.showMessageDialog(null, "Estudiante registrado correctamente");
        } catch (SQLIntegrityConstraintViolationException ex) {
            JOptionPane.showMessageDialog(null, "Ya existe un estudiante con ese documento.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, "Error al registrar estudiante: " + ex.getMessage());
        }
    }

    public void actualizarEstudiante(Estudiante e, Curso curso, Materia materia) {
        try (Connection con = conexion_BD.conectar()) {
            CallableStatement cs = con.prepareCall("{CALL sp_actualizar_estudiante(?, ?, ?, ?, ?)}");
            cs.setInt(1, e.getDocumento());
            cs.setString(2, e.getNombre());
            cs.setString(3, e.getApellido());

            
            if (curso != null) {
                cs.setInt(4, curso.getIdCurso());
            } else {
                cs.setNull(4, java.sql.Types.INTEGER);
            }

            
            if (materia != null) {
                cs.setInt(5, materia.getIdMateria());
            } else {
                cs.setNull(5, java.sql.Types.INTEGER);
            }

            cs.executeUpdate();
            JOptionPane.showMessageDialog(null, "Estudiante actualizado correctamente.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, "Error al actualizar estudiante: " + ex.getMessage());
        }
    }

    public Estudiante obtenerEstudiantePorDocumento(int documento) {
        Estudiante e = new Estudiante();
        try (Connection con = conexion_BD.conectar()) {
            String sql = """
            SELECT e.documento, e.nombre, e.apellido,
                   c.id_curso, c.grado, c.grupo
            FROM Estudiantes e
            LEFT JOIN Curso_estudiante ce ON e.documento = ce.documento
            LEFT JOIN Curso c ON ce.id_curso = c.id_curso
            WHERE e.documento = ?;
        """;

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, documento);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                e.setDocumento(rs.getInt("documento"));
                e.setNombre(rs.getString("nombre"));
                e.setApellido(rs.getString("apellido"));

               
                Curso c = new Curso();
                c.setIdCurso(rs.getInt("id_curso"));
                c.setGrado(rs.getInt("grado"));
                c.setGrupo(rs.getString("grupo"));
                e.setCurso(c);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, "Error al obtener estudiante: " + ex.getMessage());
        }
        return e;
    }

 
    public void inactivarEstudiante(int documento) {
        try (Connection con = conexion_BD.conectar()) {
            CallableStatement cs = con.prepareCall("{call sp_inactivar_estudiante(?)}");
            cs.setInt(1, documento);
            cs.executeUpdate();
            JOptionPane.showMessageDialog(null, "Estudiante inactivado correctamente");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, "Error al inactivar estudiante: " + ex.getMessage());
        }
    }

  
    public void cargarEstudiantes(JTable tb) {
        try (Connection con = conexion_BD.conectar()) {
            PreparedStatement ps = con.prepareStatement("SELECT * FROM vw_estudiantes_activos ORDER BY nombre");
            ResultSet rs = ps.executeQuery();

            DefaultTableModel modelo = new DefaultTableModel();
            modelo.addColumn("Documento");
            modelo.addColumn("Nombre");
            modelo.addColumn("Apellido");
            modelo.addColumn("Grado");
            modelo.addColumn("Grupo");
            modelo.addColumn("Estado");

            while (rs.next()) {
                Object[] fila = {
                    rs.getString("documento"),
                    rs.getString("nombre"),
                    rs.getString("apellido"),
                    rs.getInt("grado"),
                    rs.getString("grupo"),
                    rs.getString("estado")
                };
                modelo.addRow(fila);
            }

            tb.setModel(modelo);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, "Error al cargar estudiantes: " + ex.getMessage());
        }
    }

    public void cargarCursos(JComboBox<Curso> cb) {
        try (Connection con = conexion_BD.conectar()) {
            PreparedStatement ps = con.prepareStatement("SELECT id_curso, grado, grupo FROM vw_cursos_activos ORDER BY grado, grupo");
            ResultSet rs = ps.executeQuery();
            cb.removeAllItems();

            while (rs.next()) {
                Curso c = new Curso();
                c.setIdCurso(rs.getInt("id_curso"));
                c.setGrado(rs.getInt("grado"));
                c.setGrupo(rs.getString("grupo"));
                cb.addItem(c); 
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error al cargar cursos: " + e.getMessage());
        }
    }

    public void cargarMaterias(JComboBox<Materia> cb) {
        try (Connection con = conexion_BD.conectar()) {
            PreparedStatement ps = con.prepareStatement("SELECT id_materia, nombre FROM Materias WHERE estado='Activa'");
            ResultSet rs = ps.executeQuery();
            cb.removeAllItems();

            while (rs.next()) {
                Materia m = new Materia();
                m.setIdMateria(rs.getInt("id_materia"));
                m.setNombre(rs.getString("nombre"));
                cb.addItem(m); 
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error al cargar materias: " + e.getMessage());
        }
    }

    public void cargarMateriasPorCurso(JComboBox<Materia> cb_materia, int idCurso) {
        try (Connection con = conexion_BD.conectar()) {
            String sql = """
            SELECT m.id_materia, m.nombre
            FROM Materias m
            JOIN Curso_materia cm ON m.id_materia = cm.id_materia
            WHERE cm.id_curso = ? AND m.estado = 'Activa'
        """;
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, idCurso);
            ResultSet rs = ps.executeQuery();

            cb_materia.removeAllItems(); 

            while (rs.next()) {
                Materia m = new Materia();
                m.setIdMateria(rs.getInt("id_materia"));
                m.setNombre(rs.getString("nombre"));
                cb_materia.addItem(m);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error al cargar materias activas: " + e.getMessage());
        }
    }

    public List<Object[]> listarEstudiantesPorCurso(int idCurso, int idUsuario) {
        List<Object[]> lista = new ArrayList<>();

        String sql = """
        SELECT DISTINCT e.documento, e.nombre, e.apellido
        FROM Estudiantes e
        JOIN Curso_estudiante ce ON e.documento = ce.documento
        JOIN Curso c ON ce.id_curso = c.id_curso
        JOIN Curso_materia cm ON cm.id_curso = c.id_curso
        JOIN Profesor p ON cm.id_profesor = p.id_profesor
        WHERE ce.id_curso = ? 
          AND p.id_usuario = ?
          AND e.estado = 'Activo'
          AND ce.estado = 'Activo'
          AND c.estado = 'Activo'
        ORDER BY e.nombre;
    """;

        try (Connection con = conexion_BD.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idCurso);
            ps.setInt(2, idUsuario);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                lista.add(new Object[]{
                    rs.getString("documento"),
                    rs.getString("nombre"),
                    rs.getString("apellido")
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al listar estudiantes: " + e.getMessage());
        }

        return lista;
    }
}
