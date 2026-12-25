package com.example.Breathe.service;

import com.example.Breathe.DTOS.AuthResponse;
import com.example.Breathe.DTOS.LoginRequest;
import com.example.Breathe.DTOS.RegisterRequest;
import com.example.Breathe.entity.AuthProvider;
import com.example.Breathe.entity.RefreshToken;
import com.example.Breathe.entity.Role;
import com.example.Breathe.entity.User;
import com.example.Breathe.repository.RefreshTokenRepository;
import com.example.Breathe.repository.userRepository;
import com.example.Breathe.security.JWTService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {
      private final userRepository userRepo;
      private final RefreshTokenRepository refreshRepo;
      private final PasswordEncoder encode;
      private final AuthenticationManager authManager;
      private final JWTService jwtService;

      @Value("${app.jwt.refresh-expiration-ms}") private long refreshExp ;


    //->Duplicate check: userRepo.existsByEmail(req.getEmail()) prevents two accounts from sharing the same email;
//  throws IllegalArgumentException if it already exists.
//->Entity build: Maps the incoming DTO (RegisterRequest) into a User entity using Lombok's builder:
//        .password(encoder.encode(req.getPassword())) = hashes the raw password with BCryptPasswordEncoder before saving
//        .role(Role.USER) and .provider(AuthProvider.LOCAL) = sets default authorization and marks it as a local
//        email/password account (as opposed to Google OAuth 2.0).
//        Persist: userRepo.save(user) writes the row to breathe_record.user.
      public void register(RegisterRequest req){
          if(userRepo.existsByEmail(req.getEmail())) //prevents two accounts from sharing the same email; throws IllegalArgumentException if it already exists.
              throw new IllegalArgumentException("Email is already registered");

          User user = User.builder()
                  .username(req.getName())
                  .email(req.getEmail())
                  .password(encode.encode(req.getPassword()))   // NEVER store plain text
                  .role(Role.USER)
                  .provider(AuthProvider.LOCAL)
                  .build();
          userRepo.save(user);
      }

     //You wrap the user's raw email and raw password from the login form into a UsernamePasswordAuthenticationToken
    // authManager hands it to DaoAuthenticationProvider, which calls your CustomDetailservice.loadUserByUsername(email)
    // to fetch the stored BCrypt hash from MySQL, and compares the raw password against it.
    //If the email doesn't exist or the password is wrong, it immediately throws BadCredentialsException and stops below never run.
    //If password is confirmed valid, you fetch your actual User entity from the database because issueTokens(...) needs the entity object
    // (for example, to attach the user to a refresh token row in MySQL or read their email/role)
      public AuthResponse login(LoginRequest req){
          authManager.authenticate(
                  new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword()));
          // if wrong password → throws BadCredentialsException
          User user = userRepo.findByEmail(req.getEmail()).orElseThrow();
          return issueTokens(user);
      }


      //creates a fresh token pair for a logged-in user: it wipes out any old refresh token for that user,
    // saves a new opaque refresh token in MySQL, generates a short-lived JWT access token, and returns both inside AuthResponse.
     // RefreshToken rt = RefreshToken.builder()...build() = Constructs an opaque refresh token entity (not a JWT):
//              .token(UUID.randomUUID().toString()) = Random UUID string (looks up the DB row; no claims inside it).
//              .user(user) = Links the refresh token to your User entity via foreign key.
//              .expiryDate(Instant.now().plusMillis(refreshExp)) = Sets when this refresh token expires using your configured refreshExp window.
//              refreshRepo.save(rt) = Persists new refresh so  can later verify it exists, isn't expired, and belongs to that user.
//              return new AuthResponse(jwtService.generateAcesToken(user...), ...) = Mints the JWT access token (using JwtService and your HMAC key)
//              and returns the DTO containing the access token and refresh token (note the typo in the screenshot: generateAcesToken should match generateAccessToken).
    private AuthResponse issueTokens(User user) {
          refreshRepo.deleteByUser(user);
        RefreshToken rt = RefreshToken.builder()
                .token(UUID.randomUUID().toString())
                .user(user)
                .expiryDate(Instant.now().plusMillis(refreshExp))
                .build();
        refreshRepo.save(rt);
        return new AuthResponse(jwtService.generateAcessToken(user.getEmail()),rt.getToken() );
    }


    //refreshRepo.findByToken(refreshToken).orElseThrow(...) = Looks up the opaque UUID in your
    // refresh token table; if it doesn't exist (or was already deleted), throws IllegalArgumentExcep.
    //if (rt.getExpiryDate().isBefore(Instant.now())) = Checks if the stored expiry timestamp is already in the past.
    //      Inside if = Deletes that expired row (refreshRepo.delete(rt)) and throws IllegalArgumentExcep so the client has to re-authenticate.
    //      String newAccess = jwtService.generateAc = Uses the linked User entity's email to mint a fresh, short-lived JWT access token.
    //return new AuthResponse(newAccess, rt.getToken()) = Returns the new access token along with the same refresh token string.
    public AuthResponse refresh(String refreshToken){
          RefreshToken rt = refreshRepo.findByToken(refreshToken)
                  .orElseThrow(()-> new IllegalArgumentException("Invalid Refersh Token"));
          if(rt.getExpiryDate().isBefore(Instant.now())){
              refreshRepo.delete(rt);
              throw new IllegalArgumentException("Refresh token expired,login again");
          }
          String newAccess = jwtService.generateAcessToken(rt.getUser().getEmail());
          return new AuthResponse(newAccess, rt.getToken());
    }


    @Transactional
    public void logout(String refreshToken) {
        refreshRepo.findByToken(refreshToken).ifPresent(refreshRepo::delete);
    }

   
}





