package modelo;

public class Curso {

    private int idCurso;
    private String nombre;
    private int grado;
    private String grupo;
    private String salon;
    private int cupos;

    public Curso() {
    }

    public Curso(int idCurso, String nombre, int grado, String grupo, String salon, int cupos) {
        this.idCurso = idCurso;
        this.nombre = nombre;
        this.grado = grado;
        this.grupo = grupo;
        this.salon = salon;
        this.cupos = cupos;
    }

    public Curso(int idCurso, int grado, String grupo) {
        this.idCurso = idCurso;
        this.grado = grado;
        this.grupo = grupo;
    }

    public int getIdCurso() {
        return idCurso;
    }

    public void setIdCurso(int idCurso) {
        this.idCurso = idCurso;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getGrado() {
        return grado;
    }

    public void setGrado(int grado) {
        this.grado = grado;
    }

    public String getGrupo() {
        return grupo;
    }

    public void setGrupo(String grupo) {
        this.grupo = grupo;
    }

    public String getSalon() {
        return salon;
    }

    public void setSalon(String salon) {
        this.salon = salon;
    }

    public int getCupos() {
        return cupos;
    }

    public void setCupos(int cupos) {
        this.cupos = cupos;
    }

    @Override
    public String toString() {
        return grado + "° " + grupo;
    }

}
