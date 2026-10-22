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

    public static final String ROL_CLIENTE = "CLIENTE";
    public static final String ROL_PRESTADOR = "PRESTADOR";
    public static final String ROL_ADMINISTRADOR = "ADMINISTRADOR";

    private final AuthenticationErrorHandlingEntryPoint authenticationEntryPoint;
    private final AccessDeniedErrorHandler accessDeniedHandler;
    private final String secret;

    public WebSecurityConfig(AuthenticationErrorHandlingEntryPoint authenticationEntryPoint,
                             AccessDeniedErrorHandler accessDeniedHandler,
                             @Value("${jwt.secret}") String secret) {
        this.authenticationEntryPoint = authenticationEntryPoint;
        this.accessDeniedHandler = accessDeniedHandler;
        this.secret = secret;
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
                        .requestMatchers("/api/private/cliente/**").hasAuthority(ROL_CLIENTE)
                        .requestMatchers("/api/private/prestador/**").hasAuthority(ROL_PRESTADOR)
                        .requestMatchers("/api/private/admin/**").hasAuthority(ROL_ADMINISTRADOR)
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
        return new JwtProvider(secret);
    }
}
