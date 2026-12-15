/**
 * Handles the creation and validation of JWT (JSON Web Tokens).
 * Generates signed access tokens containing user information and expiration
 * details, and verifies incoming tokens to extract the authenticated user's
 * identity and email.
 */





package com.stranger.chatapp.security;


import com.stranger.chatapp.domain.UserAccount;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtService {
    private final SecretKey signingKey;
    private final Duration accessTokenTtl;

    public JwtService(
            @Value("${chatapp.security.jwt-secret}")
            String jwtSecret,
            @Value("${chatapp.security.access-token-ttl}")
            Duration accessTokenTtl) {
        this.signingKey = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8)); // object creation
        this.accessTokenTtl = accessTokenTtl;
    }

    public IssuedToken issue(UserAccount user) {
        var now = Instant.now();
        var expiresAt = now.plus(accessTokenTtl);

        // STEP 1: CREATE A JWT BUILDER
        //
        // Jwts.builder() creates a JWT builder.
        // We will use this builder to add information (claims)
        // to the token and eventually sign it.
        //
        // The token is not yet created at this point.
        var token = Jwts.builder()

                // STEP 2: SET THE SUBJECT
                //
                // The subject identifies WHO this JWT belongs to.
                //
                // Here, we use the user's database ID as the subject.
                //
                // For example:
                // user.getId().toString() -> "123"
                //
                // In the resulting JWT, this is stored as the "sub" claim.
                //
                // Later, while verifying the token, we can retrieve it using:
                // claims.getSubject()
                .subject(user.getId().toString())

                // STEP 3: ADD A CUSTOM CLAIM
                //
                // Add the user's email address to the JWT payload.
                //
                // "email" is the claim name.
                // user.getEmail() is its value.
                //
                // For example:
                // "email": "user@example.com"
                //
                // Unlike "sub", email is a custom claim that we define.
                .claim("email", user.getEmail())

                // STEP 4: SET THE TOKEN ISSUE TIME
                //
                // Record when this JWT was created.
                //
                // 'now' represents the current time (usually an Instant).
                //
                // Date.from(now) converts the Instant into a Java Date,
                // which this JJWT method accepts.
                //
                // This information is stored in the standard "iat" claim.
                .issuedAt(Date.from(now))

                // STEP 5: SET THE TOKEN EXPIRATION TIME
                //
                // Specify when this JWT should expire.
                //
                // 'expiresAt' represents the expiration time.
                //
                // For example:
                // If the token is valid for 1 hour, expiresAt
                // will be 1 hour after now.
                //
                // This information is stored in the standard "exp" claim.
                //
                // During parsing, JJWT checks this expiration.
                // An expired token will be rejected.
                .expiration(Date.from(expiresAt))

                // STEP 6: SIGN THE JWT
                //
                // Sign the token using our signingKey.
                //
                // This creates a digital signature that allows our
                // backend to verify that the token was created using
                // the expected key and has not been modified.
                //
                // The signing algorithm is selected by JJWT based
                // on the provided key.
                .signWith(signingKey)

                // STEP 7: COMPACT THE JWT
                //
                // Convert the configured JWT into its final compact
                // String representation.
                //
                // The result looks like:
                //
                // eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIxMjMiLC...
                //
                // This is the actual JWT string that we return
                // to the frontend after successful authentication.
                .compact();
        return new IssuedToken(token, expiresAt);
    }

    public ChatPrincipal parse(String token) {
        // STEP 1: CREATE A JWT PARSER
        //
        // Jwts.parser() creates a builder for configuring a JWT parser.
        //
        // The parser will be responsible for reading the JWT,
        // verifying its signature and extracting its contents.
        Claims claims = Jwts.parser()

                // STEP 2: PROVIDE THE SIGNING KEY
                //
                // Tell the parser which key must be used to verify
                // the JWT's digital signature.
                //
                // This should be the same key that was used when
                // the JWT was originally signed.
                //
                // If someone modifies the JWT's contents, its signature
                // will no longer match this key's verification result.
                .verifyWith(signingKey)

                // STEP 3: BUILD THE CONFIGURED PARSER
                //
                // Creates the actual JWT parser using the configuration
                // we provided above.
                .build()

                // STEP 4: PARSE AND VERIFY THE SIGNED JWT
                //
                // Pass the JWT string received from the client.
                //
                // JJWT verifies its signature using signingKey.
                // It also checks standard time-based claims such as
                // expiration (exp) and not-before (nbf), when present.
                //
                // If verification fails, for example because the token
                // was modified, expired or signed with another key,
                // parsing throws an exception.
                //
                // A successful result is a signed JWT (Jws).
                .parseSignedClaims(token)

                // STEP 5: EXTRACT THE PAYLOAD
                //
                // The payload contains the JWT claims.
                //
                // Claims include information such as:
                // subject (sub), expiration (exp), issued-at (iat),
                // and any custom claims you added.
                //
                // getPayload() returns those claims as a Claims object.
                .getPayload();

        return new ChatPrincipal(
                UUID.fromString(claims.getSubject()),
                claims.get("email", String.class)
        );
    }
}
