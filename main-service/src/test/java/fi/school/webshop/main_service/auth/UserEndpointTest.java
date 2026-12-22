package fi.school.webshop.main_service.auth;

import fi.school.webshop.main_service.ApiIntegrationTest;
import fi.school.webshop.main_service.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class UserEndpointTest extends ApiIntegrationTest {

    @Autowired UserRepository userRepository;

    @Value("${seed.admin.username}") String adminUsername;

    @BeforeEach
    void resetUsers() {
        // Wipe non-admin users before each test
        // The seeded admin is recreated by AdminSeeder on context startup
        // so we only delete users that tests create
        userRepository.findAll().stream()
            .filter(u -> !u.getUsername().equals(adminUsername))
            .forEach(u -> userRepository.delete(u));
    }

    @Test
    void registeringANewUserReturns201() throws Exception {
        mvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of(
                    "username", "newcustomer",
                    "password", "password123"
                ))))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.username").value("newcustomer"));
    }

    @Test
    void loggingInWithValidCredentialsReturnsToken() throws Exception {
        // Register first
        mvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of(
                    "username", "newcustomer",
                    "password", "password123"
                ))))
            .andExpect(status().isCreated());

        // Then login
        mvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of(
                    "username", "newcustomer",
                    "password", "password123"
                ))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.token").isNotEmpty())
            .andExpect(jsonPath("$.username").value("newcustomer"));
    }
}
