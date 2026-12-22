package fi.school.webshop.main_service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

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

    protected String extractToken(String loginResponseBody) throws Exception {
        return "Bearer " + json.readTree(loginResponseBody)
            .get("token").asText();
    }
}
