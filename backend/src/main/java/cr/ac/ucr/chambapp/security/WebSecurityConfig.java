package cr.ac.ucr.chambapp.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class WebSecurityConfig {

    public static final String ROLE_CLIENT = "CLIENT";
    public static final String ROLE_SERVICE_PROVIDER = "SERVICE_PROVIDER";
    public static final String ROLE_ADMIN = "ADMIN";

    private final AuthenticationErrorHandlingEntryPoint authenticationEntryPoint;
    private final AccessDeniedErrorHandler accessDeniedHandler;
    private final String secret;
    private final long jwtExpiration;

    public WebSecurityConfig(AuthenticationErrorHandlingEntryPoint authenticationEntryPoint,
                             AccessDeniedErrorHandler accessDeniedHandler,
                             @Value("${jwt.secret}") String secret,
                             @Value("${jwt.expiration}") long jwtExpiration) {
        this.authenticationEntryPoint = authenticationEntryPoint;
        this.accessDeniedHandler = accessDeniedHandler;
        this.secret = secret;
        this.jwtExpiration = jwtExpiration;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtRequestFilter requestFilter) throws Exception {
        return http
                .securityMatchers(matcher -> matcher.requestMatchers("/api/private/**"))
                .addFilterBefore(requestFilter, UsernamePasswordAuthenticationFilter.class)
                .sessionManagement(manager -> manager.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler))
                .authorizeHttpRequests(request -> request
                        .requestMatchers("/api/private/client/**").hasAuthority(ROLE_CLIENT)
                        .requestMatchers("/api/private/service-provider/**").hasAuthority(ROLE_SERVICE_PROVIDER)
                        .requestMatchers("/api/private/admin/**").hasAuthority(ROLE_ADMIN)
                        .anyRequest().authenticated())
                .cors(cors -> {
                })
                .csrf(AbstractHttpConfigurer::disable)
                .build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public JwtProvider jwtProvider() {
        return new JwtProvider(secret, jwtExpiration);
    }
}
