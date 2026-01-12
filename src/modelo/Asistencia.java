package modelo;

import java.sql.Timestamp;

public class Asistencia extends Estudiante {

    private int idAsistencia;
    private int documento;
    private int idMateria;
    private Timestamp fecha;
    private String estado;

    public Asistencia() {
    }

    public Asistencia(int idAsistencia, int documento, int idMateria, Timestamp fecha, String estado) {
        this.idAsistencia = idAsistencia;
        this.documento = documento;
        this.idMateria = idMateria;
        this.fecha = fecha;
        this.estado = estado;
    }

    public int getIdAsistencia() {
        return idAsistencia;
    }

    public void setIdAsistencia(int idAsistencia) {
        this.idAsistencia = idAsistencia;
    }

    @Override
    public int getDocumento() {
        return documento;
    }

    @Override
    public void setDocumento(int documento) {
        this.documento = documento;
    }

    public int getIdMateria() {
        return idMateria;
    }

    public void setIdMateria(int idMateria) {
        this.idMateria = idMateria;
    }

    public Timestamp getFecha() {
        return fecha;
    }

    public void setFecha(Timestamp fecha) {
        this.fecha = fecha;
    }

    @Override
    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
