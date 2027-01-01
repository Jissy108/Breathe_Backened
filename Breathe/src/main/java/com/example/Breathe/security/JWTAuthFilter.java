package com.example.Breathe.security;

import com.example.Breathe.entity.User;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@AllArgsConstructor
public class JWTAuthFilter extends OncePerRequestFilter {
     private final JWTService jwtService;
     private final CustomDetailservice userDetailService;

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain filterChain) throws ServletException, IOException {
        String header = req.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer")){
            String token = header.substring(7);
            try{
                String email = jwtService.extractEmail(token);
                if(email != null && SecurityContextHolder.getContext().getAuthentication() == null){ //
                    UserDetails user = userDetailService.loadUserByUsername(email);   // uses Spring Security's UserDetails object returned by your adapter (CustomDetailservice), not your JPA User entity.
                    if(jwtService.isValid(token,user)){
                        var auth = new UsernamePasswordAuthenticationToken( user, null,user.getAuthorities());
                        auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(req));
                        SecurityContextHolder.getContext().setAuthentication(auth);
                    }
                }
            }catch(Exception ignored){  }
        }
        filterChain.doFilter(req,res);
    }
}



//SecurityContextHolder.getContext().getAuthentication() == null inside JwtAuthFilter is
// just a request-scoped guard (avoiding duplicate work or overwriting an already-set Authentication within the same filter chain).


//HTTP Request (Authorization: Bearer <token>)
//   │
//           ▼
//   [1] OncePerRequestFilter.doFilterInternal()
//   │  Runs once per request (avoids duplicate filter execution on forwards/includes).
//        ▼
//   [2] Header Check
//   │  Reads Authorization header -> must be non-null and start with "Bearer ".
//   │  No/invalid scheme? Skip setting auth -> chain.doFilter() -> 401/403 later if protected.
//        ▼
//   [3] Token Extraction
//   │  token = header.substring(7)  (strips "Bearer ").
//        ▼
//   [4] JwtService.extractEmail(token)
//   │  Verifies HMAC signature + expiration via parseSignedClaims(), returns sub (email).
//        ▼
//   [5] Context Guard
//   │  email != null && SecurityContextHolder.getContext().getAuthentication() == null
//   │  (Don't overwrite auth if something earlier in the chain already authenticated.)
//        ▼
//   [6] CustomUserDetailsService.loadUserByUsername(email)
//   │  Queries userRepo.findByEmail(email) -> maps User entity to UserDetails.
//   ▼
//   [7] JwtService.isValid(token, user)
//   │  Re-checks signature/expiry + confirms token email matches user.getUsername().
//        ▼
//   [8] Build & Store Authentication
//   │  UsernamePasswordAuthenticationToken(user, null, user.getAuthorities())
//   │  + WebAuthenticationDetailsSource (IP / session request metadata)
//   │  -> SecurityContextHolder.getContext().setAuthentication(auth)
//   ▼
//   [9] chain.doFilter(req, res)
//   - Passes request onward to SecurityFilterChain authorization rules & Controller.
//   - the Authorization header is null (or doesn't start with "Bearer "), your JwtAuthFilter does NO JWT authentication
//       — it skips the if block and still calls chain.doFilter(req, res)
//   - JwtAuthFilter skips token work: SecurityContextHolder stays empty (Authentication remains null).
//       chain.doFilter(req, res) still runs: Some endpoints are intentionally public (like /auth/login)
//        checks your SecurityFilterChain rules (.requestMatchers("/auth/**").permitAll(), .anyRequest().authenticated()).
//         If the route is public -> request reaches the controller. If the route is protected -> AuthorizationFilter throws AccessDeniedException

//Once the auth be done after that
//       JwtAuthFilter sets SecurityContextHolder.setAuthentication(auth)
//             or Header Is null or Missing "Bearer "
//           │
//           ▼
//           [1] Remaining SecurityFilterChain filters (still inside Spring Security)
//                 │  -> AuthorizationFilter checks URL rules (e.g. permitAll vs authenticated)
//                 │  -> Does NOT call AuthenticationManager or DaoAuthenticationProvider again
//           ▼
//           [2] DispatcherServlet / Spring MVC
//                 │  -> Matches route (e.g. GET /api/tasks)
//                 │  -> Method security (if used, e.g. @PreAuthorize) checks auth.getAuthorities()
//           ▼
//           [3] Your Controller (e.g. TaskController)
//                 │  -> Can read @AuthenticationPrincipal (your UserDetails) or SecurityContextHolder
//                 │  -> Calls TaskService -> Repository -> MySQL
//           ▼
//           [4] Response goes back through filters
//                 │  -> Returns JSON / ResponseEntity to Android (e.g. 200 OK)
//           ▼
//           [5] End of request (STATELESS cleanup)
//                    -> SecurityContextHolder is cleared for that thread; no server session is kept


//Do Filter
//JwtAuthFilter (header null / no Bearer -> auth stays null)
//        │
//        ▼
//        chain.doFilter(req, res)
//           │
//           ├──▶ Remaining SecurityFilterChain filters
//           |        ├── ExceptionTranslationFilter (catches auth/access errors -> 401/403)
//           │        └── AuthorizationFilter (checks permitAll vs authenticated / roles)
//           │
//           ├──▶ If allowed: DispatcherServlet -> Controller -> Service -> Repository
//           └──▶ If blocked: 401 / 403 JSON/error response (controller never executes)


