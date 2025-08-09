package sistemareservas.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DB {
    static {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("Driver SQLite no encontrado en el classpath", e);
        }
    }


    private static final String URL = "jdbc:sqlite:sistemareservas.db";

    public static Connection getConnection() throws SQLException {
        Connection c = DriverManager.getConnection(URL);
        c.createStatement().execute("PRAGMA foreign_keys = ON");
        return c;
        // No cierres aquí esa Statement temporal; SQLite lo permite para este pragma.
    }

    public static void initSchema() {
        String u = "CREATE TABLE IF NOT EXISTS usuario(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "nombre TEXT NOT NULL," +
                "email TEXT NOT NULL UNIQUE," +
                "rol TEXT NOT NULL CHECK(rol IN ('ADMIN','USER')));";

        String r = "CREATE TABLE IF NOT EXISTS reserva(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "usuario_id INTEGER NOT NULL," +
                "recurso TEXT NOT NULL," +
                "inicio TEXT NOT NULL," +
                "fin TEXT NOT NULL," +
                "estado TEXT NOT NULL DEFAULT 'PENDIENTE' " +
                "CHECK(estado IN('PENDIENTE','CONFIRMADA','CANCELADA'))," +
                "FOREIGN KEY(usuario_id) REFERENCES usuario(id));";

        try (Connection c = getConnection(); Statement s = c.createStatement()) {
            s.execute(u);
            s.execute(r);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
