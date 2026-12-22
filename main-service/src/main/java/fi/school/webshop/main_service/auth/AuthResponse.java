package fi.school.webshop.main_service.auth;

public record AuthResponse(String token, String tokenType, String username, String role) { }
