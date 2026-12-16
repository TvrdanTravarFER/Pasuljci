package hr.krvnaveza.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.*;

import java.util.List;

@Configuration
public class JwtConfig {
    @Value("${app.security.google.client-id}")
    private String clientId;

    @Bean
    public JwtDecoder jwtDecoder() {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withJwkSetUri("https://www.googleapis.com/oauth2/v3/certs").build();
        OAuth2TokenValidator<Jwt> issuerValidator = JwtValidators.createDefaultWithIssuer("https://accounts.google.com");
        OAuth2TokenValidator<Jwt> audienceValidator = new JwtClaimValidator<List<String>>("aud", audience ->
                audience != null && audience.size()==1 && audience.contains(clientId));
        OAuth2TokenValidator<Jwt> emailValidator = new JwtClaimValidator<Boolean>("email_verified", Boolean.TRUE::equals);
        OAuth2TokenValidator<Jwt> subjectValidator = new JwtClaimValidator<String>("sub", subject ->
                subject!= null && !subject.isBlank());
        OAuth2TokenValidator<Jwt> expirationValidator = jwt ->
                jwt.getExpiresAt() != null ? OAuth2TokenValidatorResult.success() : OAuth2TokenValidatorResult.failure(new OAuth2Error(
                        "invalid_token",
                        "Token nema datum isteka.",
                        null
                ));
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                issuerValidator, audienceValidator, emailValidator, subjectValidator, expirationValidator
        ));

        return decoder;
    }
}
