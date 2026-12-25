package com.shop.auth_service;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.Instant;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.kafka.core.KafkaTemplate;

@RestController
@RequestMapping("/auth")
public class AuthController {
    public record Credentials(@NotBlank String username,
                              @Size(min = 8, max = 72) @NotNull String password) {}

    private final KafkaTemplate<String, String> kafka;
    private final AppUserRepository users;
    private final PasswordEncoder passwords;
    private final JwtEncoder jwt;

    public AuthController(AppUserRepository users, PasswordEncoder passwords,KafkaTemplate<String, String> kafka,
                          @Value("${app.jwt.secret}") String secret) {
        this.users = users;
        this.passwords = passwords;
        this.kafka = kafka;
        var key = new SecretKeySpec(secret.getBytes(), "HmacSHA256");
        this.jwt = new NimbusJwtEncoder(new ImmutableSecret<>(key));
    }

    @PostMapping("/register")
    public void register(@Valid @RequestBody Credentials c) {
        if (users.findByUsername(c.username()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
        users.save(new AppUser(c.username(), passwords.encode(c.password())));
        kafka.send("user-registered", c.username());
    }

    @PostMapping("/login")
    public String login(@Valid @RequestBody Credentials c) {
        AppUser user = users.findByUsername(c.username())
                .filter(u -> passwords.matches(c.password(), u.getPassword()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));

        var claims = JwtClaimsSet.builder()
                .subject(user.getUsername())
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(3600))
                .build();
        var header = JwsHeader.with(MacAlgorithm.HS256).build();
        return jwt.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}
