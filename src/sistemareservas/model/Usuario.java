package sistemareservas.model;

public class Usuario {
    private Long id; private String nombre, email, rol;
    public Usuario() {}
    public Usuario(Long id, String n, String e, String r){ this.id=id; this.nombre=n; this.email=e; this.rol=r; }
    public Long getId(){ return id; }            public void setId(Long id){ this.id=id; }
    public String getNombre(){ return nombre; }  public void setNombre(String v){ this.nombre=v; }
    public String getEmail(){ return email; }    public void setEmail(String v){ this.email=v; }
    public String getRol(){ return rol; }        public void setRol(String v){ this.rol=v; }
}
