package sistemareservas.service;

import sistemareservas.dao.UsuarioDAO;
import sistemareservas.model.Usuario;

public class UsuarioService {
    private final UsuarioDAO dao;
    public UsuarioService(UsuarioDAO dao){ this.dao=dao; }

    public Usuario crear(String nombre, String email, String rol) throws Exception {
        if(dao.existeEmail(email)) throw new NegocioException("Email ya registrado");
        Usuario u = new Usuario(null, nombre, email, rol);
        dao.crear(u);
        return u;
    }
}
