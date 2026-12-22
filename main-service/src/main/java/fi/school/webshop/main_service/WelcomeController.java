package fi.school.webshop.main_service;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class WelcomeController {

    @GetMapping("/")
    public String welcome() {
        return "Welcome to the Absurd Webshop — where the unicorn meat is canned fresh daily.";
    }
}