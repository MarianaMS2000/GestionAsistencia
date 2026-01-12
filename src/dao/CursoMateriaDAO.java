/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import conexion.conexion_BD;
import java.sql.*;
import java.util.*;
import javax.swing.JOptionPane;
import modelo.Materia;

public class CursoMateriaDAO {

    conexion_BD cn = new conexion_BD();

    public void asignarMateriaACurso(int idCurso, int idProfesor, int idMateria) {
        String sql = "CALL sp_asignar_materia_a_curso(?, ?, ?)";
        try (Connection con = conexion_BD.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idCurso);
            ps.setInt(2, idProfesor);
            ps.setInt(3, idMateria);
            ps.executeUpdate();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error asignando materia al curso: " + e.getMessage());
        }
    }
}
