package dao;

import conexion.conexion_BD;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import modelo.Curso;
import modelo.Materia;

public class CursoDAO {

    public void registrarCurso(Curso c) {
        try (Connection con = conexion_BD.conectar()) {
            CallableStatement cs = con.prepareCall("{call sp_registrar_curso(?, ?, ?, ?)}");
            cs.setInt(1, c.getGrado());
            cs.setString(2, c.getGrupo());
            cs.setString(3, c.getSalon());
            cs.setInt(4, c.getCupos());
            cs.executeUpdate();
            JOptionPane.showMessageDialog(null, "Curso registrado correctamente");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error al registrar curso: " + e.getMessage());
        }
    }

    public void actualizarCurso(Curso c) {
        try (Connection con = conexion_BD.conectar()) {
            CallableStatement cs = con.prepareCall("{call sp_actualizar_curso(?, ?, ?, ?, ?)}");
            cs.setInt(1, c.getIdCurso());
            cs.setInt(2, c.getGrado());
            cs.setString(3, c.getGrupo());
            cs.setString(4, c.getSalon());
            cs.setInt(5, c.getCupos());
            cs.executeUpdate();
            JOptionPane.showMessageDialog(null, "Curso actualizado correctamente");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error al actualizar curso: " + e.getMessage());
        }
    }

    public void inactivarCurso(int idCurso) {
        try (Connection con = conexion_BD.conectar()) {
            CallableStatement cs = con.prepareCall("{call sp_inactivar_curso(?)}");
            cs.setInt(1, idCurso);
            cs.executeUpdate();
            JOptionPane.showMessageDialog(null, "Curso inactivado correctamente");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error al inactivar curso: " + e.getMessage());
        }
    }

    public void listarCursos(JTable tabla) {
        try (Connection con = conexion_BD.conectar()) {
            PreparedStatement ps = con.prepareStatement("SELECT * FROM vw_cursos_activos");
            ResultSet rs = ps.executeQuery();
            DefaultTableModel modelo = new DefaultTableModel();
            modelo.addColumn("ID");
            modelo.addColumn("Grado");
            modelo.addColumn("Grupo");
            modelo.addColumn("Salón");
            modelo.addColumn("Cupos");
            modelo.addColumn("Estado");

            while (rs.next()) {
                Object[] fila = {
                    rs.getInt("id_curso"),
                    rs.getInt("grado"),
                    rs.getString("grupo"),
                    rs.getString("salon"),
                    rs.getInt("cupos"),
                    rs.getString("estado")
                };
                modelo.addRow(fila);
            }
            tabla.setModel(modelo);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error al listar cursos: " + e.getMessage());
        }
    }

    public void cargarCursos(JComboBox<Curso> combo) {
        combo.removeAllItems(); 
        try (Connection con = conexion_BD.conectar()) {
            String sql = "SELECT id_curso, grado, grupo FROM Curso WHERE estado = 'Activo'";
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                int id = rs.getInt("id_curso");
                int grado = rs.getInt("grado");
                String grupo = rs.getString("grupo");
                Curso c = new Curso(id, grado, grupo);
              
                combo.addItem(c);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error al cargar cursos: " + e.getMessage());
        }
    }

    public List<Object[]> listarCursosPorUsuario(int idUsuario) {
        List<Object[]> lista = new ArrayList<>();

        String sql = """
        SELECT DISTINCT c.grado, c.grupo, c.salon
        FROM Curso c
        JOIN Curso_materia cm ON c.id_curso = cm.id_curso
        JOIN Profesor p ON cm.id_profesor = p.id_profesor
        WHERE p.id_usuario = ?
          AND c.estado = 'Activo'
        ORDER BY c.grado, c.grupo;
    """;

        try (Connection con = conexion_BD.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                lista.add(new Object[]{
                    rs.getInt("grado"),
                    rs.getString("grupo"),
                    rs.getString("salon")
                });
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lista;
    }

    public static List<Curso> listarCursosPorProfesor(int idProfesor) {
        List<Curso> lista = new ArrayList<>();
        String sql = """
        SELECT DISTINCT c.id_curso, c.grado, c.grupo, c.salon
        FROM Curso c
        JOIN Curso_materia cm ON c.id_curso = cm.id_curso
        WHERE cm.id_profesor = ?
          AND c.estado = 'Activo'
        ORDER BY c.grado, c.grupo;
    """;

        try (Connection con = conexion_BD.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idProfesor);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Curso c = new Curso();
                c.setIdCurso(rs.getInt("id_curso"));
                c.setGrado(rs.getInt("grado"));
                c.setGrupo(rs.getString("grupo"));
                c.setSalon(rs.getString("salon"));
                lista.add(c);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al listar cursos del profesor: " + e.getMessage());
        }

        return lista;
    }

    public List<Materia> listarMateriasPorProfesor(int idUsuario) {
        List<Materia> lista = new ArrayList<>();

        String sql = """
        SELECT DISTINCT m.id_materia, m.nombre
        FROM Materias m
        JOIN Curso_materia cm ON m.id_materia = cm.id_materia
        JOIN Profesor p ON cm.id_profesor = p.id_profesor
        WHERE p.id_usuario = ? AND m.estado = 'Activa'
        ORDER BY m.nombre;
    """;

        try (Connection con = conexion_BD.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                lista.add(new Materia(rs.getInt("id_materia"), rs.getString("nombre")));
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al cargar materias del profesor: " + e.getMessage());
        }

        return lista;
    }

}
