package es.ticketdesk.dao;
import es.ticketdesk.db.Database;
import es.ticketdesk.model.User;
import es.ticketdesk.security.Passwords;
import es.ticketdesk.validation.Validators;
import java.sql.*;
import java.util.*;

public class UserDao {
    private User map(ResultSet rs) throws SQLException {
        return new User(rs.getInt("id_usuario"), rs.getString("nombre"),rs.getString("email"),rs.getString("rol"),rs.getBoolean("activo"));
    }
    public void register(String name, String email, String password) throws SQLException {
        String validName = Validators.name(name, 100, "El nombre");
        String validEmail = Validators.email(email);
        Validators.password(password);
        try(Connection c=Database.connect(); PreparedStatement ps=c.prepareStatement("INSERT INTO usuario(nombre,email,password_hash,rol,activo) VALUES(?,?,?,'USUARIO',1)")) {
            ps.setString(1,validName);ps.setString(2,validEmail);ps.setString(3,Passwords.hash(password));ps.executeUpdate();
        }
    }
    public User login(String email, String password) throws SQLException {
        if (email == null || password == null || email.isBlank() || password.isBlank()) return null;
        String validEmail;
        try { validEmail = Validators.email(email); }
        catch (IllegalArgumentException ex) { return null; }
        try(Connection c=Database.connect(); PreparedStatement ps=c.prepareStatement("SELECT * FROM usuario WHERE email=? AND activo=1")) {
            ps.setString(1,validEmail);
            try(ResultSet rs=ps.executeQuery()) { if(rs.next() && Passwords.verify(password,rs.getString("password_hash"))) return map(rs); }
        }
        return null;
    }
    public List<User> list(User actor) throws SQLException {
        if (actor == null || !actor.admin()) throw new SecurityException("Acceso reservado a administradores.");
        List<User> items=new ArrayList<>();
        try(Connection c=Database.connect();PreparedStatement ps=c.prepareStatement("SELECT * FROM usuario ORDER BY nombre"); ResultSet rs=ps.executeQuery()) {
            while(rs.next()) items.add(map(rs));
        }
        return items;
    }
    public void update(User actor, int id, String name, String role, boolean active) throws SQLException {
        if(actor == null || !actor.admin()) throw new SecurityException("Acceso reservado a administradores.");
        String validName = Validators.name(name, 100, "El nombre");
        Validators.role(role);
        if(actor.id()==id && (!role.equals("ADMIN") || !active)) throw new IllegalArgumentException("No puedes quitarte tu propio acceso de administrador.");
        try(Connection c=Database.connect();PreparedStatement ps=c.prepareStatement("UPDATE usuario SET nombre=?, rol=?, activo=? WHERE id_usuario=?")) {
            ps.setString(1,validName);ps.setString(2,role);ps.setBoolean(3,active);ps.setInt(4,id);ps.executeUpdate();
        }
    }
}
