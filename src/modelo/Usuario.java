package modelo;

public class Usuario {

    private int idUsuario;
    private String usuario;
    private String contrasena;
    private String tipoUsua;
    private String estado;

    public Usuario() {
    }

    public Usuario(int idUsuario, String usuario, String contrasena, String tipoUsua, String estado) {
        this.idUsuario = idUsuario;
        this.usuario = usuario;
        this.contrasena = contrasena;
        this.tipoUsua = tipoUsua;
        this.estado = estado;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }

    public String getTipoUsua() {
        return tipoUsua;
    }

    public void setTipoUsua(String tipoUsua) {
        this.tipoUsua = tipoUsua;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
