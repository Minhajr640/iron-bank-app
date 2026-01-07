package com.backend.banking.utils.security;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Component;

//All part of the JJWT library
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.Claims; //claims is a mapset so it accepts any maps method.



@Component
public class JwtGenerator {

    //secret key to sign with
    //Keys is a utility class to generate cryptographic keys
    //generates random values that is later added on to the signature
    private final Key SECRET_KEY = Keys.secretKeyFor(SignatureAlgorithm.HS256); 

    private final long EXPIRATION_TIME = 86400000;           


    //wrapper method for create token for seperation of concerns
    //can add extra data such as roles from here to put into claims
    public String generateToken(int olBankingId) {
        Map<String, Object> claims = new HashMap<>();
        return createToken(claims, String.valueOf(olBankingId));
    }


    // method to actually create the token using claims and OlbankingId
    public String createToken(Map<String, Object> claims, String subject) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(new Date(now))
                .setExpiration(new Date(now + EXPIRATION_TIME))
                .signWith(SECRET_KEY)
                .compact();
    }


    /* These 3 methods are all used to extract the olBankingID from the token. 
        We pass the token and behind the scenes jwts returns a set of claims
        then using extractClaim we get the olBankingId which is the "subject" of the key.
    */
    public Integer extractOlBankingId(String token) {
        return Integer.parseInt(extractClaim(token, Claims::getSubject));
    }
    private <T> T extractClaim(String token, java.util.function.Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }
    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(SECRET_KEY)     //the key i used to sign the token//used to verify the token is valid
                .build()
                .parseClaimsJws(token)
                .getBody();
    }


    //used in combination with above set of methods to validate a token belongs to the person making a request.
    //in the second method we're using extract claim once again, this time to get expiration date.
    public boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }
    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }


    //is the requestor who they say they are?
    public boolean validateToken(String token, int olBankingId) {
        final Integer extractedOlBankingId = extractOlBankingId(token);
        return (extractedOlBankingId == olBankingId && !isTokenExpired(token));
    }
}