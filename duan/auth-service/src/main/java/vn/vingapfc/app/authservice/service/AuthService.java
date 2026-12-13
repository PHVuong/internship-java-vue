
package vn.vingapfc.app.authservice.service;

import vn.vingapfc.app.authservice.dto.RegistrationRequest;
import vn.vingapfc.app.authservice.dto.RegistrationResponse;
import vn.vingapfc.app.authservice.dto.TokenResponse;
import vn.vingapfc.app.authservice.entity.User;
import vn.vingapfc.app.authservice.repository.UserRepository;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtEncoder jwtEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
    }

    public RegistrationResponse register(
            RegistrationRequest request) {
        validatePassword(request.password());

        if (userRepository.existsByUsername(request.username())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Username already exists");
        }

        String passwordHash = passwordEncoder.encode(
                request.password());

        User user = new User(
                request.username(),
                passwordHash);

        User savedUser;

        try {
            savedUser = userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Username already exists",
                    exception);
        }

        return new RegistrationResponse(
                savedUser.getId(),
                savedUser.getUsername());
    }

    public TokenResponse login(
            RegistrationRequest request) {
        validatePassword(request.password());

        User user = userRepository
                .findByUsername(request.username())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid username or password"));

        if (!passwordEncoder.matches(
                request.password(),
                user.getPasswordHash())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid username or password");
        }

        return generateToken(user);
    }

    private TokenResponse generateToken(User user) {

        Instant now = Instant.now();
        long expiresIn = 900;

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("taskhub-auth")
                .subject(user.getId().toString())
                .audience(List.of("taskhub-api"))
                .issuedAt(now)
                .expiresAt(now.plusSeconds(expiresIn))
                .build();

        JwsHeader header = JwsHeader
                .with(SignatureAlgorithm.RS256)
                .build();

        String token = jwtEncoder.encode(
                JwtEncoderParameters.from(header, claims)).getTokenValue();

        return new TokenResponse(
                token,
                "Bearer",
                expiresIn);
    }

    private void validatePassword(String password) {

        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Password must not exceed 72 bytes");
        }
    }
}
