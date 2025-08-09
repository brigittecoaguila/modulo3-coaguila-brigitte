package sistemareservas.dao;

import sistemareservas.model.Usuario;
import sistemareservas.util.DB;

import java.sql.*;
import java.util.*;

public class UsuarioDAO implements CrudDAO<Usuario,Long> {

    public void crear(Usuario u) throws SQLException {
        String sql="INSERT INTO usuario(nombre,email,rol) VALUES(?,?,?)";
        try(Connection c=DB.getConnection();
            PreparedStatement ps=c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){
            ps.setString(1,u.getNombre());
            ps.setString(2,u.getEmail());
            ps.setString(3,u.getRol());
            ps.executeUpdate();
            try(ResultSet rs=ps.getGeneratedKeys()){ if(rs.next()) u.setId(rs.getLong(1)); }
        }
    }

    public Optional<Usuario> leer(Long id) throws SQLException {
        String sql="SELECT * FROM usuario WHERE id=?";
        try(Connection c=DB.getConnection(); PreparedStatement ps=c.prepareStatement(sql)){
            ps.setLong(1,id);
            try(ResultSet rs=ps.executeQuery()){ return rs.next()? Optional.of(map(rs)) : Optional.empty(); }
        }
    }

    public List<Usuario> listar() throws SQLException {
        List<Usuario> out=new ArrayList<>();
        try(Connection c=DB.getConnection(); ResultSet rs=c.createStatement().executeQuery("SELECT * FROM usuario")){
            while(rs.next()) out.add(map(rs));
        }
        return out;
    }

    public void actualizar(Usuario u) throws SQLException {
        String sql="UPDATE usuario SET nombre=?, email=?, rol=? WHERE id=?";
        try(Connection c=DB.getConnection(); PreparedStatement ps=c.prepareStatement(sql)){
            ps.setString(1,u.getNombre());
            ps.setString(2,u.getEmail());
            ps.setString(3,u.getRol());
            ps.setLong(4,u.getId());
            ps.executeUpdate();
        }
    }

    public void eliminar(Long id) throws SQLException {
        try(Connection c=DB.getConnection(); PreparedStatement ps=c.prepareStatement("DELETE FROM usuario WHERE id=?")){
            ps.setLong(1,id);
            ps.executeUpdate();
        }
    }

    public boolean existeEmail(String email) throws SQLException {
        String sql="SELECT 1 FROM usuario WHERE LOWER(email)=LOWER(?)";
        try(Connection c=DB.getConnection(); PreparedStatement ps=c.prepareStatement(sql)){
            ps.setString(1,email);
            try(ResultSet rs=ps.executeQuery()){ return rs.next(); }
        }
    }

    private Usuario map(ResultSet rs) throws SQLException {
        return new Usuario(
                rs.getLong("id"),
                rs.getString("nombre"),
                rs.getString("email"),
                rs.getString("rol")
        );
    }
}
