/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;
import Vista.*;
import conexion.conexion_BD;
/**
 *
 * @author User
 */
public class Gestion {
    
   public static void main(String[] args) {
        window frame = new window();
        frame.setVisible(true);
        frame.setTitle("Sistema de Gestion");
        frame.setLocationRelativeTo(null);
        conexion_BD BDC = new conexion_BD();
        conexion_BD.conectar();
        if (BDC != null) {
            System.out.println("Conectado correctamente");
        } else {
            System.out.println("No se pudo conectar");
        }

    } 
  }  
