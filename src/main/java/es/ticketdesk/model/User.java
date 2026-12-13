package es.ticketdesk.model;
public record User(int id, String name, String email, String role, boolean active) {
    public boolean admin() { return "ADMIN".equals(role); }
    @Override public String toString() { return name + " (" + email + ")"; }
}
