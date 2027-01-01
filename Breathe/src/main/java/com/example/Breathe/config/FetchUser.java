package com.example.Breathe.config;

import com.example.Breathe.entity.User;
import com.example.Breathe.exception.ResourceNotFoundException;
import com.example.Breathe.repository.userRepository;
import lombok.AllArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;



@Component
@AllArgsConstructor
public class FetchUser {
    private final userRepository userRepo;

    public User get(){
        Authentication auth= SecurityContextHolder.getContext().getAuthentication();
        if(auth == null || !auth.isAuthenticated()){
            throw new AccessDeniedException("Not authenticated");
        }
        return userRepo.findByEmail(auth.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

}
//This class acts as a helper class its architecture choice
//Avoids copy-pasting: Both TaskService and NoteService need the logged-in User entity to attach user_id and run findByUserId... queries.
//If SecurityContextHolder has no auth or the DB row is missing, you throw AccessDeniedException / ResourceNotFoundException in one place instead of repeating null checks.
//Keeps security clean: Business services stay focused on tasks/notes rather than reaching into SecurityContextHolder directly.


// - SecurityContextHolder: Spring Security's storage box for the current thread (each incoming request runs on its own thread).
// Think of it like a clipboard attached to this specific request.
// - .getContext(): Opens that clipboard to get the SecurityContext object holding security info for this request.
// - .getAuthentication(): Pulls out the Authentication object that your JWTAuthFilter put there earlier after verifying the Bearer token.
// - Authentication auth = ...: Saves it in a variable so you can check auth.isAuthenticated() or grab the user's email with auth.getName().

//isAuthenticated() is a built-in method on Spring Security's Authentication interface—calling it does not jump back into your SecurityFilterChain. By the time your code calls !auth.isAuthenticated(), the filter chain has already finished running for this request.