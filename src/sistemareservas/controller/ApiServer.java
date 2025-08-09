package sistemareservas.controller;


import com.google.gson.*;
import com.sun.net.httpserver.*;
import io.swagger.v3.oas.annotations.*;
import io.swagger.v3.oas.annotations.responses.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import sistemareservas.service.*;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;

import java.io.*; import java.net.InetSocketAddress; import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime; import java.time.format.DateTimeFormatter;

@Tag(name="API SistemaReservas")
public class ApiServer {
    private final UsuarioService us; private final ReservaService rs; private final Gson gson = new GsonBuilder()
            .registerTypeAdapter(LocalDateTime.class,
                    (JsonSerializer<LocalDateTime>) (src, t, ctx) -> new JsonPrimitive(src.format(F)))
            .create();
    private static final DateTimeFormatter F = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public ApiServer(UsuarioService us, ReservaService rs){ this.us=us; this.rs=rs; }

    public void start(int port) throws IOException {
        HttpServer s = HttpServer.create(new InetSocketAddress(port), 0);
        s.createContext("/api/usuarios", this::usuarios);
        s.createContext("/api/reservas", this::reservas);
        s.setExecutor(null); s.start();
        System.out.println("API escuchando en http://localhost:"+port);
    }

    @Operation(summary="Crear usuario") @ApiResponses({@ApiResponse(responseCode="201"),@ApiResponse(responseCode="400")})
    private void usuarios(HttpExchange ex) throws IOException {
        if(!"POST".equalsIgnoreCase(ex.getRequestMethod())){ send(ex,405,""); return; }
        try{
            var j = JsonParser.parseString(new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8)).getAsJsonObject();
            var u = us.crear(j.get("nombre").getAsString(), j.get("email").getAsString(), j.get("rol").getAsString());
            send(ex,201,gson.toJson(u));
        }catch(Exception e){ send(ex,400, err(e.getMessage())); }
    }

    @Operation(summary="Crear/Cancelar reserva")
    private void reservas(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath(); String method = ex.getRequestMethod();
        try{
            if("POST".equalsIgnoreCase(method) && "/api/reservas".equals(path)){
                var j = JsonParser.parseString(new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8)).getAsJsonObject();
                var r = rs.reservar(
                        j.get("usuarioId").getAsLong(),
                        j.get("recurso").getAsString(),
                        LocalDateTime.parse(j.get("inicio").getAsString(), F),
                        LocalDateTime.parse(j.get("fin").getAsString(), F)
                );
                send(ex,201,gson.toJson(r));
            } else if("DELETE".equalsIgnoreCase(method) && path.matches("/api/reservas/\\d+")){
                Long id = Long.parseLong(path.substring(path.lastIndexOf('/')+1));
                rs.cancelar(id); send(ex,204,"");
            } else { send(ex,405,""); }
        }catch(Exception e){ send(ex,400, err(e.getMessage())); }
    }

    private static String err(String m){ return "{\"error\":\""+m+"\"}"; }
    private void send(HttpExchange ex,int status,String json) throws IOException {
        byte[] b=json.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().add("Content-Type","application/json; charset=utf-8");
        ex.sendResponseHeaders(status,b.length);
        try(OutputStream os=ex.getResponseBody()){ os.write(b); }
    }
}
