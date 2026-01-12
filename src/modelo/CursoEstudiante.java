package modelo;

public class CursoEstudiante {

    private int idCursoEstudiante;
    private int idCurso;
    private int documento; // referencia a documento
    private int idMateria;

    public CursoEstudiante() {
    }

    public CursoEstudiante(int idCursoEstudiante, int idCurso, int idEstudiante, int idMateria) {
        this.idCursoEstudiante = idCursoEstudiante;
        this.idCurso = idCurso;
        this.documento = idEstudiante;
        this.idMateria = idMateria;
    }

    public int getIdCursoEstudiante() {
        return idCursoEstudiante;
    }

    public void setIdCursoEstudiante(int idCursoEstudiante) {
        this.idCursoEstudiante = idCursoEstudiante;
    }

    public int getIdCurso() {
        return idCurso;
    }

    public void setIdCurso(int idCurso) {
        this.idCurso = idCurso;
    }

    public int getDocumento() {
        return documento;
    }

    public void setDocumento(int idEstudiante) {
        this.documento = idEstudiante;
    }

    public int getIdMateria() {
        return idMateria;
    }

    public void setIdMateria(int idMateria) {
        this.idMateria = idMateria;
    }
}
