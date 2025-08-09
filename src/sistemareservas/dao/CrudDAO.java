package sistemareservas.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface CrudDAO<T,K> {
    void crear(T t) throws SQLException;
    Optional<T> leer(K id) throws SQLException;
    List<T> listar() throws SQLException;
    void actualizar(T t) throws SQLException;
    void eliminar(K id) throws SQLException;
}
