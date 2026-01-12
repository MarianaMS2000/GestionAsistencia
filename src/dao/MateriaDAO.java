package dao;

import conexion.conexion_BD;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import modelo.Curso;
import modelo.Materia;
import modelo.Profesor;

public class MateriaDAO {

    public int registrarMateria(Materia m) {
        int idMateria = -1;
        try (Connection con = conexion_BD.conectar()) {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO Materias (nombre, id_profesor, estado) VALUES (?, ?, 'Activa')",
                    PreparedStatement.RETURN_GENERATED_KEYS
            );
            ps.setString(1, m.getNombre());
            ps.setInt(2, m.getIdProfesor());
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                idMateria = rs.getInt(1);
            }

            JOptionPane.showMessageDialog(null, "Materia registrada correctamente");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error al registrar materia: " + e.getMessage());
        }
        return idMateria;
    }

    public void actualizarMateria(Materia m) {
        try (Connection con = conexion_BD.conectar()) {
            PreparedStatement ps = con.prepareStatement("CALL sp_actualizar_materia(?, ?, ?)");
            ps.setInt(1, m.getIdMateria());
            ps.setString(2, m.getNombre());
            ps.setInt(3, m.getIdProfesor());
            ps.executeUpdate();
            JOptionPane.showMessageDialog(null, "Materia actualizada correctamente");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error al actualizar materia: " + e.getMessage());
        }
    }

    public void cargarMaterias(JTable tb_materias) {
        try (Connection con = conexion_BD.conectar()) {
            String sql = "SELECT * FROM vw_materias_activas";

            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            DefaultTableModel modelo = new DefaultTableModel();
            modelo.addColumn("ID");
            modelo.addColumn("Nombre");
            modelo.addColumn("Profesor");
            modelo.addColumn("Estado");

            while (rs.next()) {
                modelo.addRow(new Object[]{
                    rs.getInt("id_materia"),
                    rs.getString("nombre_materia"),
                    rs.getString("profesor"),
                    rs.getString("estado")
                });
            }

            tb_materias.setModel(modelo);
            tb_materias.revalidate();
            tb_materias.repaint();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error al cargar materias: " + e.getMessage());
        }
    }

    public void eliminarMateria(int idMateria) {
        try (Connection con = conexion_BD.conectar()) {
           
            PreparedStatement ps = con.prepareStatement("CALL sp_inactivar_materia(?)");
            ps.setInt(1, idMateria);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(null, "Materia eliminada correctamente");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error al eliminar materia: " + e.getMessage());
        }
    }

    public void cargarProfesores(JComboBox<Profesor> cb_profe) {
        try (Connection con = conexion_BD.conectar()) {
            PreparedStatement ps = con.prepareStatement("SELECT id_profesor, nombre FROM Profesor WHERE estado = 'Activo'");
            ResultSet rs = ps.executeQuery();

            cb_profe.removeAllItems();

            while (rs.next()) {
                Profesor profesor = new Profesor();
                profesor.setIdProfesor(rs.getInt("id_profesor"));
                profesor.setNombre(rs.getString("nombre"));
                cb_profe.addItem(profesor);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error al cargar profesores: " + e.getMessage());
        }
    }

    public List<Materia> listarMateriasPorProfesor(int idUsuario) {
        List<Materia> lista = new ArrayList<>();

        String sql = """
        SELECT m.id_materia, m.nombre
        FROM Materias m
        INNER JOIN Profesor p ON m.id_profesor = p.id_profesor
        WHERE p.id_usuario = ?
        ORDER BY m.nombre;
    """;

        try (Connection con = conexion_BD.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Materia m = new Materia();
                m.setIdMateria(rs.getInt("id_materia"));
                m.setNombre(rs.getString("nombre"));
                lista.add(m);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al listar materias del profesor: " + e.getMessage());
        }

        return lista;
    }

    public List<Object[]> listarMateriasPorUsuario(int idUsuario) {
        List<Object[]> lista = new ArrayList<>();

        String sql = """
            SELECT DISTINCT m.id_materia, m.nombre AS materia, c.grado, c.grupo
            FROM Materias m
            JOIN Curso_materia cm ON m.id_materia = cm.id_materia
            JOIN Profesor p ON cm.id_profesor = p.id_profesor
            JOIN Curso c ON cm.id_curso = c.id_curso
            WHERE p.id_usuario = ?
            ORDER BY c.grado, c.grupo, m.nombre
        """;

        try (Connection con = conexion_BD.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                lista.add(new Object[]{
                    rs.getInt("id_materia"),
                    rs.getString("materia"),
                    rs.getInt("grado"),
                    rs.getString("grupo")
                });
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lista;
    }

    public Materia obtenerMateriaPorId(int idMateria) {
        Materia m = new Materia();
        try (Connection con = conexion_BD.conectar()) {
            String sql = """
            SELECT m.id_materia, m.nombre AS nombre_materia, 
                   p.id_profesor, p.nombre AS nombre_profesor,
                   c.id_curso, c.grado, c.grupo
            FROM Materias m
            LEFT JOIN Profesor p ON m.id_profesor = p.id_profesor
            LEFT JOIN Curso_materia cm ON m.id_materia = cm.id_materia
            LEFT JOIN Curso c ON cm.id_curso = c.id_curso
            WHERE m.id_materia = ?;
        """;

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, idMateria);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                m.setIdMateria(rs.getInt("id_materia"));
                m.setNombre(rs.getString("nombre_materia"));

                // Profesor asociado
                Profesor p = new Profesor();
                p.setIdProfesor(rs.getInt("id_profesor"));
                p.setNombre(rs.getString("nombre_profesor"));
                m.setProfesor(p);

                // Curso asociado
                Curso c = new Curso();
                c.setIdCurso(rs.getInt("id_curso"));
                c.setGrado(rs.getInt("grado"));
                c.setGrupo(rs.getString("grupo"));
                m.setCurso(c);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error al obtener materia: " + e.getMessage());
        }
        return m;
    }


    public void cargarMateriasPorCursoYProfesor(JComboBox<Materia> combo, int idCurso, int idProfesor) {
        combo.removeAllItems();
        String sql = """
        SELECT DISTINCT m.id_materia, m.nombre
        FROM Curso_materia cm
        JOIN Materias m ON cm.id_materia = m.id_materia
        WHERE cm.id_curso = ? AND cm.id_profesor = ? AND m.estado = 'Activa'
        ORDER BY m.nombre
    """;
        try (Connection con = conexion_BD.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCurso);
            ps.setInt(2, idProfesor);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Materia m = new Materia();
                m.setIdMateria(rs.getInt("id_materia"));
                m.setNombre(rs.getString("nombre"));
                combo.addItem(m);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error al cargar materias por curso: " + e.getMessage());
        }
    }

}
