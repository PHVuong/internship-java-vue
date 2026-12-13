package vn.vingapfc.app.taskservice;

import jakarta.servlet.DispatcherType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.converter.RsaKeyConverters;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimNames;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.web.SecurityFilterChain;

import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

@Configuration
public class TaskSecurity {

        private static final Pattern UUID_PATTERN = Pattern.compile(
                        "[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-"
                                        + "[0-9a-fA-F]{4}-[0-9a-fA-F]{12}");

        @Bean
        SecurityFilterChain taskFilterChain(HttpSecurity http) throws Exception {
                return http
                                .csrf(csrf -> csrf.disable())
                                .sessionManagement(session -> session
                                                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                                .authorizeHttpRequests(auth -> auth
                                                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                                                .anyRequest().authenticated())
                                .oauth2ResourceServer(oauth -> oauth.jwt(Customizer.withDefaults()))
                                .build();
        }

        @Bean
        JwtDecoder jwtDecoder(
                        @Value("${app.jwt.public-key}") Resource publicKeyFile,
                        @Value("${app.jwt.issuer}") String issuer,
                        @Value("${app.jwt.audience}") String audience) throws IOException {
                try (var input = publicKeyFile.getInputStream()) {
                        var publicKey = RsaKeyConverters.x509().convert(input);
                        var decoder = NimbusJwtDecoder.withPublicKey(publicKey)
                                        .signatureAlgorithm(SignatureAlgorithm.RS256)
                                        .build();

                        var audienceValidator = new JwtClaimValidator<List<String>>(
                                        JwtClaimNames.AUD, value -> value != null && value.contains(audience));

                        var subjectValidator = new JwtClaimValidator<String>(
                                        JwtClaimNames.SUB,
                                        value -> value != null && UUID_PATTERN.matcher(value).matches());

                        var expirationValidator = new JwtClaimValidator<Instant>(
                                        JwtClaimNames.EXP, Objects::nonNull);

                        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                                        JwtValidators.createDefaultWithIssuer(issuer),
                                        audienceValidator,
                                        subjectValidator,
                                        expirationValidator));

                        return decoder;
                }
        }
}