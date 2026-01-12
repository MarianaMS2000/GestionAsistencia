package modelo;

public class CursoMateria {

    private int idCurMat;
    private int idCurso;
    private int idMateria;
    private String estado;

    public CursoMateria() {
    }

    public CursoMateria(int idCurMat, int idCurso, int idMateria, String estado) {
        this.idCurMat = idCurMat;
        this.idCurso = idCurso;
        this.idMateria = idMateria;
        this.estado = estado;
    }

    public int getIdCurMat() {
        return idCurMat;
    }

    public void setIdCurMat(int idCurMat) {
        this.idCurMat = idCurMat;
    }

    public int getIdCurso() {
        return idCurso;
    }

    public void setIdCurso(int idCurso) {
        this.idCurso = idCurso;
    }

    public int getIdMateria() {
        return idMateria;
    }

    public void setIdMateria(int idMateria) {
        this.idMateria = idMateria;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
