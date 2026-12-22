package fi.school.webshop.main_service.auth;

import fi.school.webshop.main_service.user.Role;
import fi.school.webshop.main_service.user.User;
import fi.school.webshop.main_service.user.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminSeeder implements CommandLineRunner {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final String adminUsername;
    private final String adminPassword;

    public AdminSeeder(UserRepository users, PasswordEncoder encoder,
                       @Value("${seed.admin.username}") String adminUsername,
                       @Value("${seed.admin.password}") String adminPassword) {
        this.users = users;
        this.encoder = encoder;
        this.adminUsername = adminUsername;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(String... args) {
        if (!users.existsByUsername(adminUsername)) {
            users.save(new User(adminUsername, encoder.encode(adminPassword), Role.ADMIN));
        }
    }
}