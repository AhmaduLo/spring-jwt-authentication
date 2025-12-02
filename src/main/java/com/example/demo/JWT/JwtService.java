package com.example.demo.JWT;

import com.example.demo.entity.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.security.Key;
import java.util.Date;

@Service
public class JwtService {

    // Clé secrète pour signer les tokens (doit être longue et complexe)
    @Value("${jwt.secret}")
    private String SECRET_KEY;

    // Durée de validité du token (24 heures en millisecondes)
    private final long EXPIRATION_TIME = 86400000; // 24 * 60 * 60 * 1000

    /*
    Analogie : C'est comme transformer une clé physique en carte magnétique électronique pour qu'elle soit compatible avec la serrure électronique.
     */
    private Key getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(SECRET_KEY);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    // Méthode 1 : Générer un token
    public String generateToken(String email, Role role) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + EXPIRATION_TIME);

        var builder = Jwts.builder()
                .setIssuedAt(now)                                       // Date de création
                .setExpiration(expiryDate)                              // Date d'expiration
                .signWith(getSigningKey())                              // Signature avec la clé secrète
                .setSubject(email)                                      // Email dans le token
                .claim("role", role);

        return builder.compact();

    }

    // Méthode 2 : Extraire l'email du token
    public String extractEmail(String token) {
        return extractAllClaims(token).getSubject();
    }

    public String extractRole(String token) {
        return extractAllClaims(token).get("role").toString();
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith((SecretKey) getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    // Méthode 3 : Valider un token
    public boolean isTokenValid(String token) {
        try{
            Claims claims = extractAllClaims(token);
            return !claims.getExpiration().before(new Date());
        }catch(Exception e){
            return false;
        }
    }
}
