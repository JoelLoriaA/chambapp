package cr.ac.ucr.chambapp.security;


import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;
import java.util.Date;
import java.util.Map;
import java.util.function.Function;

public class JwtProvider {

    private static final int MIN_KEY_BYTES = 64;
    private final SecretKey key;
    private final long expiration;

    public JwtProvider(String secret, long expiration) {
        this.expiration = expiration;
        byte[] keyBytes = Base64.getDecoder().decode(secret);
        if (keyBytes.length < MIN_KEY_BYTES) {
            throw new IllegalArgumentException("JWT_SECRET debe tener al menos 64 bytes codificados en Base64");
        }
        key = new SecretKeySpec(keyBytes, "HmacSHA512");
    }

    public String getUsernameFromToken(String token) {
        return getClaimFromToken(token, Claims::getSubject);
    }

    public Date getExpirationDateFromToken(String token) {
        return getClaimFromToken(token, Claims::getExpiration);
    }

    public <T> T getClaimFromToken(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = getAllClaimsFromToken(token);
        return claimsResolver.apply(claims);
    }

    public Claims getAllClaimsFromToken(String token) {
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }

    public Boolean isTokenExpired(String token) {
        final Date expiration = getExpirationDateFromToken(token);
        return expiration.before(new Date());
    }

    public String generateToken(AuthenticatedUser user) {
        Map<String, Object> claims = user.toMap();
        return doGenerateToken(claims, user.getUsername());
    }

    private String doGenerateToken(Map<String, Object> claims, String subject) {
        return Jwts.builder()
                .claims(claims)
                .subject(subject)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + this.expiration))
                .signWith(key, Jwts.SIG.HS512).compact();
    }

    public Boolean isValidToken(String token) {
        if (token == null) {
            return false;
        }
        try {
            return !isTokenExpired(token);
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

}
