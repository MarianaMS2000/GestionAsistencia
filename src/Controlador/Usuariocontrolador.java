package controlador;

import dao.UsuarioDAO;
import modelo.Usuario;
import javax.swing.*;

public class Usuariocontrolador {

    private UsuarioDAO dao = new UsuarioDAO();

    /**
     * Verifica las credenciales del usuario y retorna el objeto Usuario si son correctas.
     */
    public Usuario login(JTextField tf_usuario, JPasswordField tf_contrasena) {
        String usuario = tf_usuario.getText();
        String contrasena = String.valueOf(tf_contrasena.getPassword());

        if (usuario.isEmpty() || contrasena.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Debe ingresar usuario y contraseña");
            return null;
        }

        Usuario u = dao.login(usuario, contrasena);

        if (u != null) {
            System.out.println("Usuario autenticado: " + u.getUsuario() + " (" + u.getTipoUsua() + ")");
        }

        return u;
    }
}