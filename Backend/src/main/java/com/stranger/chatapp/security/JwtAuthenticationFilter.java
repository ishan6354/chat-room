package com.stranger.chatapp.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.Email;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;





// Extends Spring's OncePerRequestFilter.
//
// This makes JwtAuthFilter a servlet filter that is designed
// to execute once per request dispatch.
//
// Spring handles checking whether this filter has already
// executed for the current dispatch.
//
// We implement doFilterInternal() to define our own logic:
// extracting the JWT, validating it, and storing the
// authenticated user in Spring Security's SecurityContext.


@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        // This is an HTTP header, not a STOMP header.
        var authorization = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (authorization != null && authorization.startsWith("Bearer ")) {

            try {
                var principal = jwtService.parse(authorization.substring(7));


                // CREATE AN AUTHENTICATION OBJECT
                //
                // Spring Security needs an Authentication object to
                // represent the currently authenticated user.
                //
                // Arguments:
                //
                // principal:
                // The identity returned by jwtService.parse().
                //
                // null:
                // Credentials are not needed here because the JWT has
                // already been validated. We don't store the password.
                //
                // List.of():
                // An empty list of granted authorities (roles/permissions).
                //
                // authenticated():
                // Creates an Authentication object marked as authenticated.
                var authentication = UsernamePasswordAuthenticationToken.authenticated(
                        principal, null, List.of()
                );


                // STORE AUTHENTICATION IN SPRING SECURITY CONTEXT
                //
                // SecurityContextHolder provides access to the
                // SecurityContext associated with the current request thread.
                //
                // getContext() retrieves that context.
                //
                // setAuthentication() stores our Authentication object in it.
                //
                // From this point, Spring Security can identify the
                // authenticated user while processing this HTTP request.
                SecurityContextHolder.getContext().setAuthentication(authentication);

            } catch (RuntimeException invalidToken) {

                // HANDLE AN INVALID JWT
                //
                // If JWT parsing or verification fails, clear the
                // SecurityContext so that an invalid token does not
                // leave an previously authenticated identity in the context.
                //
                // Notice that we don't send an error response here.
                // We allow the filter chain to continue.
                // If the endpoint requires authentication, Spring Security's
                // authorization process will reject the unauthenticated request.
                SecurityContextHolder.clearContext();
            }
        }


        // CONTINUE THE HTTP FILTER CHAIN
        //
        // Pass the request to the next filter in Spring Security's
        // filter chain.
        //
        // Eventually, the request reaches the appropriate controller
        // if it passes the security checks.
        //
        // This line runs whether:
        // 1. A valid JWT was provided.
        // 2. No JWT was provided.
        // 3. An invalid JWT was provided.
        filterChain.doFilter(request, response);
    }
}
