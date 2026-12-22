package fi.school.webshop.main_service;

import org.junit.jupiter.api.Test;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class SmokeTest extends ApiIntegrationTest {

    @Test
    void welcomeEndpointResponds() throws Exception {
        mvc.perform(get("/"))
            .andExpect(status().isOk())
            .andExpect(content().string(
                "Welcome to the Absurd Webshop — where the unicorn meat is canned fresh daily."
            ));
    }
}
