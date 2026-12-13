package es.ticketdesk.dao;
import es.ticketdesk.db.Database;
import es.ticketdesk.model.*;
import es.ticketdesk.validation.Validators;
import java.sql.*;
import java.util.*;

public class CategoryDao {
    public List<Category> list() throws SQLException {
        List<Category> out=new ArrayList<>();
        try(Connection c=Database.connect();PreparedStatement ps=c.prepareStatement("SELECT * FROM categoria ORDER BY nombre");ResultSet rs=ps.executeQuery()) {
            while(rs.next()) out.add(new Category(rs.getInt("id_categoria"),rs.getString("nombre"),rs.getString("descripcion")));
        }
        return out;
    }
    public void save(User actor, Integer id, String name, String desc) throws SQLException {
        if(actor == null || !actor.admin()) throw new SecurityException("Acceso reservado a administradores.");
        String validName = Validators.name(name, 80, "El nombre de la categoría");
        if(desc == null) desc = "";
        if(desc.length() > 255) throw new IllegalArgumentException("La descripción debe tener como máximo 255 caracteres.");
        String sql=id==null?"INSERT INTO categoria(nombre,descripcion) VALUES(?,?)":"UPDATE categoria SET nombre=?,descripcion=? WHERE id_categoria=?";
        try(Connection c=Database.connect();PreparedStatement ps=c.prepareStatement(sql)) {
            ps.setString(1,validName);ps.setString(2,desc.trim());if(id!=null)ps.setInt(3,id);ps.executeUpdate();
        }
    }
    public void delete(User actor,int id) throws SQLException {
        if(actor == null || !actor.admin()) throw new SecurityException("Acceso reservado a administradores.");
        try(Connection c=Database.connect();PreparedStatement ps=c.prepareStatement("DELETE FROM categoria WHERE id_categoria=?")) {
            ps.setInt(1,id);ps.executeUpdate();
        }
    }
}
