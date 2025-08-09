package sistemareservas.service;

import sistemareservas.dao.ReservaDAO;
import sistemareservas.model.Reserva;
import java.time.LocalDateTime;

public class ReservaService {
    private final ReservaDAO dao;
    public ReservaService(ReservaDAO dao){ this.dao=dao; }

    public Reserva reservar(Long usuarioId, String recurso, LocalDateTime ini, LocalDateTime fin) throws Exception {
        if(fin.isBefore(ini)) throw new NegocioException("Hora de fin < inicio");
        Reserva cand = new Reserva(null, usuarioId, recurso, ini, fin, "PENDIENTE");
        if(dao.existeSolape(cand)) throw new NegocioException("Recurso ocupado");
        dao.crear(cand); return cand;
    }

    public void cancelar(Long id) throws Exception {
        Reserva r = dao.leer(id).orElseThrow(() -> new NegocioException("No existe la reserva"));
        r.setEstado("CANCELADA"); dao.actualizar(r);
    }
}
