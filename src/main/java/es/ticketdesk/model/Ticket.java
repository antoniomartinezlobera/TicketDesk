package es.ticketdesk.model;
public record Ticket(int id, int userId, String userName, int categoryId, String category,
                     String title, String description, String priority, String status, String created) { }
