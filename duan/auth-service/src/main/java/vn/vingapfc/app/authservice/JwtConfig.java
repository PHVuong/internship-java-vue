package vn.vingapfc.app.authservice;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.security.converter.RsaKeyConverters;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import java.io.IOException;

@Configuration
public class JwtConfig {

    @Bean
    JwtEncoder jwtEncoder(
            @Value("${app.jwt.private-key}") Resource privateKeyFile,
            @Value("${app.jwt.public-key}") Resource publicKeyFile
    ) throws IOException {
        try (var privateInput = privateKeyFile.getInputStream();
             var publicInput = publicKeyFile.getInputStream()) {

            var privateKey = RsaKeyConverters.pkcs8().convert(privateInput);
            var publicKey = RsaKeyConverters.x509().convert(publicInput);

            var rsaKey = new RSAKey.Builder(publicKey)
                    .privateKey(privateKey)
                    .build();

            return new NimbusJwtEncoder(new ImmutableJWKSet<>(new JWKSet(rsaKey)));
        }
    }
}