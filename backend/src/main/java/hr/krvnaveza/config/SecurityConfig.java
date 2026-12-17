package hr.krvnaveza.config;

import hr.krvnaveza.security.GoogleJwtAuthenticationConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final GoogleJwtAuthenticationConverter authenticationConverter;

    public SecurityConfig(GoogleJwtAuthenticationConverter authenticationConverter){
        this.authenticationConverter = authenticationConverter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception{
        http.csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth ->
                        // api endpoint
                        auth.requestMatchers(
                                HttpMethod.GET,
                                "/api/centri",
                                "/api/centri/*",
                                "/api/akcije/javne",
                                "/api/zalihe",
                                "/api/centri/*/radno-vrijeme"
                        ).permitAll()
                                // prijavljeni korisnik
                                .requestMatchers("/api/auth/me")
                                .authenticated()
                                // admin
                                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                                // darivatelj
                                .requestMatchers("/api/profil","/api/profil/**").hasRole("DONOR")
                                // STAFF doze krvi
                                .requestMatchers("/api/doze", "/api/doze/**").hasRole("STAFF")
                                // STAFF obrada dolaska
                                .requestMatchers("/api/dolasci/**").hasRole("STAFF")
                                // DONOR podnosenje zahtjeva
                                .requestMatchers(HttpMethod.POST, "/api/zahtjevi-za-ulogu").hasRole("DONOR")
                                .requestMatchers(HttpMethod.GET, "/test/oauth-test.html").permitAll()
                                .anyRequest().denyAll()
                ).oauth2ResourceServer(oauth2 ->
                        oauth2.jwt(jwt ->
                                jwt.jwtAuthenticationConverter(authenticationConverter)));

        return http.build();
    }
}
