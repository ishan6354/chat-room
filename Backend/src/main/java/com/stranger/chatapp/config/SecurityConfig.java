package com.stranger.chatapp.config;

import com.stranger.chatapp.security.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFilter;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
public class SecurityConfig {
    private final List<String> allowedOrigins;

    public SecurityConfig(
            @Value("${chatapp.websocket.allow-origins}") String allowedOrigins
    ) {
        this.allowedOrigins = Arrays.asList(allowedOrigins.split(","));
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        var configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(allowedOrigins);
        configuration.setAllowedMethods(
                List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS")
        );
        configuration.setAllowedHeaders(List.of("Authorization", "Content-type", "X-Request-Id"));
        configuration.setExposedHeaders(List.of("X-Request-Id"));
        configuration.setAllowCredentials(true);

        configuration.setMaxAge(3600L);

        var source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationFilter jwtAuthenticationFilter
    ) {

        // STEP 1: DISABLE CSRF PROTECTION
        //
        // CSRF = Cross-Site Request Forgery.
        //
        // Spring Security enables CSRF protection by default.
        //
        // We disable it here because this application uses
        // stateless JWT-based authentication for its HTTP APIs.
        //
        // This setting applies to this HTTP SecurityFilterChain.
        return http.csrf(AbstractHttpConfigurer::disable)


                // STEP 2: ENABLE CORS
                //
                // CORS = Cross-Origin Resource Sharing.
                //
                // It controls which frontend origins are allowed
                // to make cross-origin HTTP requests to our backend.
                //
                // withDefaults() tells Spring Security to use its
                // default CORS integration.
                .cors(Customizer.withDefaults())


                // STEP 3: CONFIGURE SESSION MANAGEMENT
                //
                // STATELESS means Spring Security will not use an
                // HTTP session to remember the user's authentication
                // between separate HTTP requests.
                //
                // Instead, the frontend sends its JWT with each
                // protected HTTP request.
                //
                // Our JwtAuthenticationFilter validates that JWT
                // and establishes authentication for that request.
                //
                // This does NOT mean that WebSocket connections
                // or STOMP sessions cannot maintain their own state.
                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )


                // STEP 4: DEFINE WHICH HTTP ENDPOINTS ARE PUBLIC
                //
                // We now configure the authorization rules.
                //
                // These rules decide whether a request is allowed
                // to proceed based on its URL and authentication status.
                .authorizeHttpRequests(auth -> auth


                        // PUBLIC AUTHENTICATION ENDPOINTS
                        //
                        // Allow everyone to access endpoints under:
                        //
                        // /api/auth/**
                        // Users must be able to log in or register
                        // without already having a JWT.
                        //
                        // /ws/**:
                        // Allows the HTTP WebSocket handshake endpoint
                        // without requiring HTTP authentication.
                        //
                        // We authenticate the WebSocket user later
                        // through STOMP CONNECT using
                        // WebSocketAuthInterceptor.
                        //
                        // /test/**:
                        // Makes your test endpoints publicly accessible.
                        .requestMatchers(
                                "/api/auth/**",
                                "/ws/**",
                                "/test/**"
                        ).permitAll()


                        // PUBLIC FRONTEND FILES
                        //
                        // Allow everyone to access these resources
                        // without providing a JWT.
                        //
                        // Examples:
                        // GET /
                        // GET /index.html
                        // GET /demo.css
                        // GET /demo.js
                        .requestMatchers(
                                "/",
                                "/index.html",
                                "/demo.css",
                                "/demo.js"
                        ).permitAll()


                        // PUBLIC ACTUATOR ENDPOINTS
                        //
                        // Allow access to application health and
                        // information endpoints.
                        //
                        // /actuator/health/**:
                        // Used to check whether the application is healthy.
                        //
                        // /actuator/info:
                        // Provides application information.
                        .requestMatchers(
                                "/actuator/health/**",
                                "/actuator/info"
                        ).permitAll()


                        // ALLOW HTTP OPTIONS REQUESTS
                        //
                        // OPTIONS requests are commonly sent by browsers
                        // as CORS preflight requests.
                        //
                        // Before sending certain cross-origin requests,
                        // the browser asks the backend whether the
                        // intended request is permitted.
                        //
                        // Allow OPTIONS requests for every URL.
                        .requestMatchers(
                                HttpMethod.OPTIONS,
                                "/**"
                        ).permitAll()


                        // STEP 5: PROTECT EVERYTHING ELSE
                        //
                        // Any HTTP request that didn't match one of
                        // the public rules above must be authenticated.
                        //
                        // These requests need a valid authentication
                        // established by our JwtAuthenticationFilter.
                        .anyRequest().authenticated()
                )


                // STEP 6: REGISTER OUR CUSTOM JWT FILTER
                //
                // addFilterBefore() tells Spring Security where
                // our custom JWT filter should execute.
                //
                // JwtAuthenticationFilter:
                // Our filter that extracts and validates the JWT.
                //
                // UsernamePasswordAuthenticationFilter.class:
                // The reference filter whose position we use.
                //
                // Our JWT filter will execute BEFORE Spring's
                // UsernamePasswordAuthenticationFilter.
                //
                // This allows our filter to establish authentication
                // in the SecurityContext before later authorization
                // checks are performed.
                .addFilterBefore(
                        jwtAuthenticationFilter,
                        AuthenticationFilter.class
                )


                // STEP 7: BUILD THE SECURITY FILTER CHAIN
                //
                // Finalize the configuration and create the
                // SecurityFilterChain object.
                //
                // Because this method has @Bean, Spring registers
                // the returned SecurityFilterChain in its
                // ApplicationContext.
                //
                // Spring Security uses this chain to process
                // incoming HTTP requests.
                .build();
    }


}
