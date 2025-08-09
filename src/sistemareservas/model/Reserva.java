package sistemareservas.model;

import java.time.LocalDateTime;

public class Reserva {
    private Long id, usuarioId; private String recurso, estado;
    private LocalDateTime inicio, fin;

    public Reserva() {}
    public Reserva(Long id, Long u, String rec, LocalDateTime i, LocalDateTime f, String e){
        this.id=id; this.usuarioId=u; this.recurso=rec; this.inicio=i; this.fin=f; this.estado=e;
    }
    public Long getId(){ return id; }                 public void setId(Long v){ id=v; }
    public Long getUsuarioId(){ return usuarioId; }   public void setUsuarioId(Long v){ usuarioId=v; }
    public String getRecurso(){ return recurso; }     public void setRecurso(String v){ recurso=v; }
    public LocalDateTime getInicio(){ return inicio; }public void setInicio(LocalDateTime v){ inicio=v; }
    public LocalDateTime getFin(){ return fin; }      public void setFin(LocalDateTime v){ fin=v; }
    public String getEstado(){ return estado; }       public void setEstado(String v){ estado=v; }
}
