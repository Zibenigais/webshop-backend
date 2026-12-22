package fi.school.webshop.product_service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;

@SpringBootTest
@AutoConfigureMockMvc
public abstract class ApiIntegrationTest {

    @Autowired
    protected MockMvc mvc;

    @Autowired
    protected ObjectMapper json;

    protected String toJson(Object object) throws Exception {
        return json.writeValueAsString(object);
    }

    @Value("${jwt.secret}")
    private String jwtSecret;

    // Signs a token the way the Main Service does, with the shared secret.
    protected String tokenFor(String username, String role) {
        return "Bearer " + Jwts.builder()
            .subject(username)
            .claim("role", role)
            .signWith(Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8)))
            .compact();
    }
}
