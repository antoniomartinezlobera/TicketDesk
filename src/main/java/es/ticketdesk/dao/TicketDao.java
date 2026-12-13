package es.ticketdesk.dao;
import es.ticketdesk.db.Database;
import es.ticketdesk.model.*;
import es.ticketdesk.validation.Validators;
import java.sql.*;
import java.util.*;

public class TicketDao {
    private static final String BASE="SELECT i.*,u.nombre AS usuario_nombre,c.nombre AS categoria_nombre FROM incidencia i JOIN usuario u ON i.id_usuario=u.id_usuario JOIN categoria c ON i.id_categoria=c.id_categoria";
    private Ticket map(ResultSet rs) throws SQLException {
        return new Ticket(rs.getInt("id_incidencia"),rs.getInt("id_usuario"),rs.getString("usuario_nombre"),rs.getInt("id_categoria"),rs.getString("categoria_nombre"),rs.getString("titulo"),rs.getString("descripcion"),rs.getString("prioridad"),rs.getString("estado"),rs.getString("fecha_creacion"));
    }
    public List<Ticket> list(User actor) throws SQLException {
        List<Ticket> out=new ArrayList<>();
        String sql=BASE+(actor.admin()?"":" WHERE i.id_usuario=?")+" ORDER BY i.fecha_creacion DESC, i.id_incidencia DESC";
        try(Connection c=Database.connect();PreparedStatement ps=c.prepareStatement(sql)) {
            if(!actor.admin())ps.setInt(1,actor.id());
            try(ResultSet rs=ps.executeQuery()){while(rs.next())out.add(map(rs));}
        }
        return out;
    }
    public void create(User actor,int categoryId,String title,String description,String priority) throws SQLException {
        if (actor == null) throw new SecurityException("Debes iniciar sesión.");
        Validators.ticket(title, description, priority, "Pendiente");
        try(Connection c=Database.connect();PreparedStatement ps=c.prepareStatement("INSERT INTO incidencia(id_usuario,id_categoria,titulo,descripcion,prioridad,estado) VALUES(?,?,?,?,?,'Pendiente')")) {
            ps.setInt(1,actor.id());ps.setInt(2,categoryId);ps.setString(3,title.trim());ps.setString(4,description.trim());ps.setString(5,priority);ps.executeUpdate();
        }
    }
    public void update(User actor,Ticket ticket,int categoryId,String title,String description,String priority,String status) throws SQLException {
        if(actor == null || !actor.admin())throw new SecurityException("Solo un administrador puede editar incidencias.");
        if(ticket == null)throw new IllegalArgumentException("Selecciona una incidencia.");
        Validators.ticket(title, description, priority, status);
        try(Connection c=Database.connect();PreparedStatement ps=c.prepareStatement("UPDATE incidencia SET id_categoria=?,titulo=?,descripcion=?,prioridad=?,estado=? WHERE id_incidencia=?")) {
            ps.setInt(1,categoryId);ps.setString(2,title.trim());ps.setString(3,description.trim());ps.setString(4,priority);ps.setString(5,status);ps.setInt(6,ticket.id());ps.executeUpdate();
        }
    }
    public void delete(User actor,int id) throws SQLException {
        if(actor == null || !actor.admin())throw new SecurityException("Solo un administrador puede borrar incidencias.");
        try(Connection c=Database.connect();PreparedStatement ps=c.prepareStatement("DELETE FROM incidencia WHERE id_incidencia=?")) {
            ps.setInt(1,id);ps.executeUpdate();
        }
    }
}
