package controlador;

import dao.ProfesorDAO;
import modelo.Profesor;
import javax.swing.*;

public class ProfesorControlador {
    
    private final ProfesorDAO dao = new ProfesorDAO();

  
    public void registrarProfesor(JTextField tf_nombre, JTextField tf_usuario, JTextField tf_contrasena, JTable tb_mod_pro) {
        if (tf_nombre.getText().trim().isEmpty() || tf_usuario.getText().trim().isEmpty() || tf_contrasena.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Todos los campos son obligatorios");
            return;
        }

        Profesor p = new Profesor();
        p.setNombre(tf_nombre.getText().trim());
        dao.registrarProfesor(p, tf_usuario.getText().trim(), tf_contrasena.getText().trim());

       
        dao.cargarProfesores(tb_mod_pro);
    }


    public void mostrarProfesores(JTable tb_mod_pro) {
        dao.cargarProfesores(tb_mod_pro);
    }

    public void actualizarProfesor(JTable tb_mod_pro, JTextField tf_nombre_profe, JTextField tf_usuario, JTextField tf_contrasena) {
        int fila = tb_mod_pro.getSelectedRow();
        if (fila >= 0) {
            Profesor p = new Profesor();
            p.setIdProfesor(Integer.parseInt(tb_mod_pro.getValueAt(fila, 0).toString()));
            p.setNombre(tf_nombre_profe.getText().trim());
            
            dao.actualizarProfesor(p, tf_usuario.getText().trim(), tf_contrasena.getText().trim());

            dao.cargarProfesores(tb_mod_pro);
        } else {
            JOptionPane.showMessageDialog(null, "Seleccione un profesor para actualizar");
        }
    }
    

    public void inactivarProfesor(JTable tb_mod_pro) {
        int fila = tb_mod_pro.getSelectedRow();
        if (fila >= 0) {
            int id = Integer.parseInt(tb_mod_pro.getValueAt(fila, 0).toString());
            dao.inactivarProfesor(id);

            
            dao.cargarProfesores(tb_mod_pro);
        } else {
            JOptionPane.showMessageDialog(null, "Seleccione un profesor para inactivar");
        }
    }


    public void tablaClickCargarCampos(JTable tb_mod_pro, JTextField tf_nombre, JTextField tf_usuario) {
        int fila = tb_mod_pro.getSelectedRow();
        if (fila != -1) {
            tf_nombre.setText(tb_mod_pro.getValueAt(fila, 1).toString());
            tf_usuario.setText(tb_mod_pro.getValueAt(fila, 2).toString());
        }
    }
}
