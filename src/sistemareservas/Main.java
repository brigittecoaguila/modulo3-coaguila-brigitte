package sistemareservas;

import sistemareservas.controller.ApiServer;
import sistemareservas.dao.*; import sistemareservas.service.*; import sistemareservas.util.DB;

public class Main {
    public static void main(String[] args) throws Exception {
        DB.initSchema(); // crea las tablas si no existen
        new ApiServer(new UsuarioService(new UsuarioDAO()),
                new ReservaService(new ReservaDAO()))
                .start(8080);
    }
}
