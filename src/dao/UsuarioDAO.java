package dao;

import conexion.conexion_BD;
import java.sql.*;
import javax.swing.*;
import modelo.Usuario;

public class UsuarioDAO {

    /**
     * Verifica las credenciales de un usuario para el inicio de sesión.
     * Retorna el objeto Usuario si las credenciales son correctas.
     */
 // 👉 Método para autenticar usuario
    public Usuario login(String usuario, String contrasena) {
        Usuario u = null;
        try (Connection con = conexion_BD.conectar()) {
            String sql = "SELECT * FROM Usuario WHERE usuario=? AND contrasena=? AND estado='Activo'";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, usuario);
            ps.setString(2, contrasena);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                u = new Usuario();
                u.setIdUsuario(rs.getInt("id_usuario"));
                u.setUsuario(rs.getString("usuario"));
                u.setContrasena(rs.getString("contrasena"));
                u.setTipoUsua(rs.getString("tipo_usua"));
                u.setEstado(rs.getString("estado"));

                System.out.println("Usuario autenticado correctamente (" + u.getTipoUsua() + ")");
            } else {
                JOptionPane.showMessageDialog(null, "Usuario o contraseña incorrectos o inactivos");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al validar login: " + e.getMessage());
        }
        return u;
    }
}

