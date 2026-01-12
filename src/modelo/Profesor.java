package modelo;

public class Profesor extends Usuario {

    private int idProfesor;
    private String nombre;
    private int idUsuario;
    private String estado;

    public Profesor() {
    }

    public Profesor(int idProfesor, String nombre, int idUsuario, String estado) {
        this.idProfesor = idProfesor;
        this.nombre = nombre;
        this.idUsuario = idUsuario;
        this.estado = estado;
    }

    public int getIdProfesor() {
        return idProfesor;
    }

    public void setIdProfesor(int idProfesor) {
        this.idProfesor = idProfesor;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    @Override
    public int getIdUsuario() {
        return idUsuario;
    }

    @Override
    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    @Override
    public String getEstado() {
        return estado;
    }

    @Override
    public void setEstado(String estado) {
        this.estado = estado;
    }

    @Override
    public String toString() {
        return nombre + " (ID: " + idProfesor + ")";
    }

}
