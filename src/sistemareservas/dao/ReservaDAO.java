package sistemareservas.dao;

import sistemareservas.model.Reserva;
import sistemareservas.util.DB;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ReservaDAO implements CrudDAO<Reserva,Long> {
    private static final DateTimeFormatter F = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public void crear(Reserva r) throws SQLException {
        String sql="INSERT INTO reserva(usuario_id,recurso,inicio,fin,estado) VALUES(?,?,?,?,?)";
        try(Connection c=DB.getConnection();
            PreparedStatement ps=c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){
            ps.setLong(1,r.getUsuarioId());
            ps.setString(2,r.getRecurso());
            ps.setString(3,r.getInicio().format(F));
            ps.setString(4,r.getFin().format(F));
            ps.setString(5,r.getEstado());
            ps.executeUpdate();
            try(ResultSet rs=ps.getGeneratedKeys()){ if(rs.next()) r.setId(rs.getLong(1)); }
        }
    }

    public Optional<Reserva> leer(Long id) throws SQLException {
        String sql="SELECT * FROM reserva WHERE id=?";
        try(Connection c=DB.getConnection(); PreparedStatement ps=c.prepareStatement(sql)){
            ps.setLong(1,id);
            try(ResultSet rs=ps.executeQuery()){
                return rs.next()? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    public List<Reserva> listar() throws SQLException {
        List<Reserva> out=new ArrayList<>();
        try(Connection c=DB.getConnection();
            ResultSet rs=c.createStatement().executeQuery("SELECT * FROM reserva")){
            while(rs.next()) out.add(map(rs));
        }
        return out;
    }

    public void actualizar(Reserva r) throws SQLException {
        String sql="UPDATE reserva SET usuario_id=?,recurso=?,inicio=?,fin=?,estado=? WHERE id=?";
        try(Connection c=DB.getConnection(); PreparedStatement ps=c.prepareStatement(sql)){
            ps.setLong(1,r.getUsuarioId());
            ps.setString(2,r.getRecurso());
            ps.setString(3,r.getInicio().format(F));
            ps.setString(4,r.getFin().format(F));
            ps.setString(5,r.getEstado());
            ps.setLong(6,r.getId());
            ps.executeUpdate();
        }
    }

    public void eliminar(Long id) throws SQLException {
        try(Connection c=DB.getConnection(); PreparedStatement ps=c.prepareStatement("DELETE FROM reserva WHERE id=?")){
            ps.setLong(1,id);
            ps.executeUpdate();
        }
    }

    public boolean existeSolape(Reserva cand) throws SQLException {
        String sql="SELECT 1 FROM reserva WHERE recurso=? AND inicio < ? AND ? < fin LIMIT 1";
        try(Connection c=DB.getConnection(); PreparedStatement ps=c.prepareStatement(sql)){
            ps.setString(1, cand.getRecurso());
            ps.setString(2, cand.getFin().format(F));
            ps.setString(3, cand.getInicio().format(F));
            try(ResultSet rs=ps.executeQuery()){ return rs.next(); }
        }
    }

    private Reserva map(ResultSet rs) throws SQLException {
        return new Reserva(
                rs.getLong("id"),
                rs.getLong("usuario_id"),
                rs.getString("recurso"),
                LocalDateTime.parse(rs.getString("inicio"), F),
                LocalDateTime.parse(rs.getString("fin"), F),
                rs.getString("estado")
        );
    }
}
