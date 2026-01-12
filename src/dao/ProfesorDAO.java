package dao;

import conexion.conexion_BD;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import modelo.Curso;
import modelo.Profesor;

public class ProfesorDAO {

    //Registrar profesor con validación de usuario duplicado
    public static void registrarProfesor(Profesor p, String usuario, String contrasena) {
        try (Connection con = conexion_BD.conectar()) {

            // Verificar si el usuario ya existe
            PreparedStatement check = con.prepareStatement("SELECT COUNT(*) FROM Usuario WHERE usuario = ?");
            check.setString(1, usuario);
            ResultSet rs = check.executeQuery();
            rs.next();
            if (rs.getInt(1) > 0) {
                JOptionPane.showMessageDialog(null, "El usuario '" + usuario + "' ya existe. Elige otro nombre.");
                return;
            }

            // Insertar profesor y usuario
            PreparedStatement ps = con.prepareStatement("CALL sp_registrar_profesor(?, ?, ?)");
            ps.setString(1, p.getNombre());
            ps.setString(2, usuario);
            ps.setString(3, contrasena);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(null, "Profesor registrado correctamente");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error al registrar profesor: " + e.getMessage());
        }
    }

    // Actualizar profesor
    public static void actualizarProfesor(Profesor p, String usuario, String contrasena) {
        try (Connection con = conexion_BD.conectar()) {
            PreparedStatement ps = con.prepareStatement("CALL sp_actualizar_profesor(?, ?, ?, ?)");
            ps.setInt(1, p.getIdProfesor());
            ps.setString(2, p.getNombre());
            ps.setString(3, usuario);
            ps.setString(4, contrasena);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(null, "Profesor actualizado correctamente");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error al actualizar profesor: " + e.getMessage());
        }
    }

    public Profesor obtenerProfesorPorId(int idProfesor) {
        Profesor p = new Profesor();
        try (Connection con = conexion_BD.conectar()) {
            String sql = """
            SELECT p.id_profesor, p.nombre, u.usuario, u.contrasena
            FROM Profesor p
            JOIN Usuario u ON p.id_usuario = u.id_usuario
            WHERE p.id_profesor = ?;
        """;
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, idProfesor);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                p.setIdProfesor(rs.getInt("id_profesor"));
                p.setNombre(rs.getString("nombre"));
                p.setUsuario(rs.getString("usuario"));
                p.setContrasena(rs.getString("contrasena"));
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error al obtener profesor: " + e.getMessage());
        }
        return p;
    }

    public int obtenerIdProfesorPorUsuario(int idUsuario) {
        int idProfesor = -1;
        try (Connection con = conexion_BD.conectar()) {
            PreparedStatement ps = con.prepareStatement(
                    "SELECT id_profesor FROM Profesor WHERE id_usuario = ?"
            );
            ps.setInt(1, idUsuario);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                idProfesor = rs.getInt("id_profesor");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error al obtener id del profesor: " + e.getMessage());
        }
        return idProfesor;
    }

    public void cargarProfesores(JTable tb_mod_pro) {
        try (Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/gestion_asistencia",
                "root", "my-secret-pw")) {

            PreparedStatement ps = con.prepareStatement("SELECT * FROM vw_profesores_activos ORDER BY nombre");
            ResultSet rs = ps.executeQuery();

            DefaultTableModel modelo = new DefaultTableModel() {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            modelo.addColumn("ID");
            modelo.addColumn("Nombre");
            modelo.addColumn("Usuario");
            modelo.addColumn("Materias");
            modelo.addColumn("Estado");

            
            modelo.setRowCount(0);

            while (rs.next()) {
                String materias = rs.getString("materias_asignadas");
                if (materias == null || materias.trim().isEmpty()) {
                    materias = "— Sin materias —";
                } else {
                    materias = materias.replace(", ", "\n");
                }

                modelo.addRow(new Object[]{
                    rs.getInt("id_profesor"),
                    rs.getString("nombre"),
                    rs.getString("usuario"),
                    materias,
                    rs.getString("estado")
                });
            }

            tb_mod_pro.setModel(modelo);
            tb_mod_pro.revalidate();
            tb_mod_pro.repaint();

            tb_mod_pro.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
                @Override
                public java.awt.Component getTableCellRendererComponent(
                        JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {

                    JTextArea area = new JTextArea(value != null ? value.toString() : "");
                    area.setLineWrap(true);
                    area.setWrapStyleWord(true);
                    area.setFont(table.getFont());
                    area.setEditable(false);
                    area.setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
                    area.setForeground(isSelected ? table.getSelectionForeground() : table.getForeground());
                    area.setBorder(null);
                    return area;
                }
            });

            for (int i = 0; i < tb_mod_pro.getRowCount(); i++) {
                tb_mod_pro.setRowHeight(i, 80);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error al cargar profesores: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Inactivar profesor
    public static void inactivarProfesor(int idProfesor) {
        try (Connection con = conexion_BD.conectar()) {
            PreparedStatement ps = con.prepareStatement("CALL sp_inactivar_profesor(?)");
            ps.setInt(1, idProfesor);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(null, "Profesor inactivado correctamente");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error al inactivar profesor: " + e.getMessage());
        }
    }

    public void cargarCursosPorProfesor(JComboBox<Curso> combo, int idProfesor) {
        combo.removeAllItems(); 
        try (Connection con = conexion_BD.conectar()) {
            String sql = """
            SELECT DISTINCT c.id_curso, c.grado, c.grupo
            FROM Curso c
            INNER JOIN Curso_materia cm ON c.id_curso = cm.id_curso
            WHERE cm.id_profesor = ? AND c.estado = 'Activo';
        """;

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, idProfesor);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                int id = rs.getInt("id_curso");
                int grado = rs.getInt("grado");
                String grupo = rs.getString("grupo");
                Curso c = new Curso(id, grado, grupo);
                combo.addItem(c);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error al cargar cursos del profesor: " + e.getMessage());
        }
    }

}
