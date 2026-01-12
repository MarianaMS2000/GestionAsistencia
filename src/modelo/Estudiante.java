package modelo;

public class Estudiante {

    private int documento;
    private String nombre;
    private String apellido;
    private String estado;
    private Curso curso;

    public Curso getCurso() {
        return curso;
    }

    public void setCurso(Curso curso) {
        this.curso = curso;
    }

    public Estudiante() {
    }

    public Estudiante(int documento, String nombre, String apellido, String estado) {
        this.documento = documento;
        this.nombre = nombre;
        this.apellido = apellido;
        this.estado = estado;
    }

    public int getDocumento() {
        return documento;
    }

    public void setDocumento(int documento) {
        this.documento = documento;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
