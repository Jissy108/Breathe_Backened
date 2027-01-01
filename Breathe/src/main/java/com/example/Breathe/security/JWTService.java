package com.example.Breathe.security;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoder;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Date;

@Service
public class JWTService {
    @Value("${breathe_jwt_secret}") private String secret;
    @Value("${app.jwt.access-expiration-ms}") private long acessExp;

    private SecretKey key(){
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
    }

    public String generateAcessToken(String email){
        return Jwts.builder()
                .subject(email)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + acessExp))
                .signWith(key())
                .compact();
    }

    public boolean isValid(String token, UserDetails user){
        try{
            return extractEmail(token).equals(user.getUsername());
        }catch(JwtException | IllegalArgumentException e){
            return false;
        }
    }
    public String extractEmail(String token){
        return Jwts.parser().verifyWith(key()).build()
                .parseSignedClaims(token).getPayload().getSubject();
    }

}

//Key()
//-> key() = Builds the HMAC signing key (doesnt form hash or does encoding instaed sign the key)
//Keys.hmacShaKeyFor(...) turns those raw bytes into a signing SecretKey so need raw byte but our password be in base64 format so
// Decoders.BASE64.decode(secret) decodes it into raw bytes, and wraps it in a SecretKey for HMAC-SHA signing (Keys.hmacShaKeyFor(...)). JJWT infers
// the HMAC-SHA algorithm family from that key's byte length (e.g., HS256/HS384/HS512).
// Decoders is the holder class  that exposes BASE64.decoder that convert to raw string


//creates the acess token
//generateAcessToken(String email)
//-> generateAccessToken(String email) = Builds & signs a JWT string (does not put in AuthResponse DTO just generate token) = Sets sub = email,
// iat = now, exp = now + accessExp, signs the payload with key(), and .compact() serializes it into the 3-part
// header.payload.signature String. Your AuthService then puts that string inside AuthResponse.
//-> Why it calls key() inside the builder = Signing the token's header + payload requires the cryptographic key material,
// which is why .signWith(key()) sits right before .compact().

//extractEmail()
//-> Jwts.parser().verifyWith(key()).build() :  Creates a parser configured with your server's HMAC SecretKey (the same key
//that signed the token when it was created).
//---
//-> .parseSignedClaims(token) = Splits the header.payload.signature string, recomputes the signature using key(),
//and compares it to the signature attached to the token. It also checks timestamps like exp (expiration).
//        -> If someone modified even one character of the email inside the payload -> signature mismatch ->
//           throws SignatureException (a subclass of JwtException).
//        -> If the token's exp time has passed -> throws ExpiredJwtException (also a subclass of JwtException).
//        -> If the string is garbage or missing dots -> throws MalformedJwtException.
//---
//-> .getPayload().getSubject() = Only runs if the signature and expiration checks passed.
//It grabs the sub claim (which you set with .subject(email) in generateAccessToken) and returns that email string.




//isValid()
//-> Calls extractEmail(token) inside try = This single call implicitly verifies the signature, structure, and expiration
//because parseSignedClaims(token) throws immediately if any of those fail.
//---
//-> Compares .equals(user.getUsername()) = Confirms the token actually belongs to the UserDetails you loaded from your database via CustomDetailservice (where getUsername() returns user.getEmail()).
// That guards against a valid token for User A being mismatched with User B's loaded details.
//----
//-> catch (JwtException | IllegalArgumentException e) = Instead of letting an exception crash your filter
// with a messy 500 error when a client sends an old, tampered, or blank token, it catches those failures and cleanly returns false.
// Your JWT filter then simply leaves SecurityContextHolder empty, and Spring Security rejects the request with 401/403.
//---

//      Flow
//When Android sends Authorization: Bearer <accessToken>.
//-> Your JwtAuthFilter strips "Bearer " and calls extractEmail(token) to find out who the token claims to be (and confirm the token hasn't been tampered with or expired).
//-> Using that email, the filter calls customDetailservice.loadUserByUsername(email) to fetch UserDetails from MySQL.
// -> The filter calls isValid(token, userDetails) as the final gate: if true, it puts an authenticated UsernamePasswordAuthenticationToken into
// SecurityContextHolder for this single request.