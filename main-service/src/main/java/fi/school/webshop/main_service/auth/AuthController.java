package fi.school.webshop.main_service.auth;

import fi.school.webshop.main_service.user.Role;
import fi.school.webshop.main_service.user.User;
import fi.school.webshop.main_service.user.UserRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final CustomUserDetailsService userDetailsService;
    private final JwtService jwtService;

    public AuthController(UserRepository users, PasswordEncoder encoder,
                          CustomUserDetailsService userDetailsService, JwtService jwtService) {
        this.users = users;
        this.encoder = encoder;
        this.userDetailsService = userDetailsService;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request) {
        if (users.existsByUsername(request.username())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already taken");
        }
        User saved = users.save(
            new User(request.username(), encoder.encode(request.password()), Role.USER));
        return new UserResponse(saved.getId(), saved.getUsername(), saved.getRole().name());
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        UserDetails user;
        try {
            user = userDetailsService.loadUserByUsername(request.username());
        } catch (Exception notFound) {
            throw new BadCredentialsException("Invalid username or password");
        }
        if (!encoder.matches(request.password(), user.getPassword())) {
            throw new BadCredentialsException("Invalid username or password");
        }
        String role = user.getAuthorities().iterator().next()
                          .getAuthority().substring("ROLE_".length());
        String token = jwtService.generateToken(user.getUsername(), role);
        return new AuthResponse(token, "Bearer", user.getUsername(), role);
    }
}