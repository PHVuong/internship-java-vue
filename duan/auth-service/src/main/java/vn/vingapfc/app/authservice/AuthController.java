package vn.vingapfc.app.authservice;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final JdbcClient db;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;

    public AuthController(
            JdbcClient db,
            PasswordEncoder passwordEncoder,
            JwtEncoder jwtEncoder
    ) {
        this.db = db;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
    }

    @PostMapping("/register")
    public ResponseEntity<RegistrationResponse> register(
            @Valid @RequestBody RegistrationRequest request
    ) {
        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            return ResponseEntity.badRequest().build();
        }

        UUID id = UUID.randomUUID();
        String passwordHash = passwordEncoder.encode(request.password());

        try {
            db.sql("""
                    INSERT INTO app_users (id, username, password_hash)
                    VALUES (:id, :username, :passwordHash)
                    """)
                    .param("id", id)
                    .param("username", request.username())
                    .param("passwordHash", passwordHash)
                    .update();
        } catch (DuplicateKeyException exception) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new RegistrationResponse(id, request.username()));
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(
            @Valid @RequestBody RegistrationRequest request
    ) {
        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            return ResponseEntity.badRequest().build();
        }

        var user = db.sql("""
                SELECT id, password_hash
                FROM app_users
                WHERE username = :username
                """)
                .param("username", request.username())
                .query((rs, rowNum) -> new LoginUser(
                        rs.getObject("id", UUID.class),
                        rs.getString("password_hash")))
                .optional();

        if (user.isEmpty()
                || !passwordEncoder.matches(request.password(), user.get().passwordHash())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Instant now = Instant.now();
        long expiresIn = 900;

        var claims = JwtClaimsSet.builder()
                .issuer("taskhub-auth")
                .subject(user.get().id().toString())
                .audience(List.of("taskhub-api"))
                .issuedAt(now)
                .expiresAt(now.plusSeconds(expiresIn))
                .build();

        var header = JwsHeader.with(SignatureAlgorithm.RS256).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims))
                .getTokenValue();

        return ResponseEntity.ok(new TokenResponse(token, "Bearer", expiresIn));
    }

    public record RegistrationRequest(
            @NotBlank @Pattern(regexp = "[A-Za-z0-9_]{3,30}") String username,
            @NotBlank @Size(min = 8, max = 72) String password
    ) {}

    public record RegistrationResponse(UUID id, String username) {}

    private record LoginUser(UUID id, String passwordHash) {}

    public record TokenResponse(String accessToken, String tokenType, long expiresIn) {}
}