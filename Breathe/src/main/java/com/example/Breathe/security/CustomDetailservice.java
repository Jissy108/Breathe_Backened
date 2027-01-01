package com.example.Breathe.security;

import com.example.Breathe.entity.User;
import com.example.Breathe.repository.userRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor   //why thw heck is thi not working because lombok plugin issue was their

public class CustomDetailservice implements UserDetailsService {
    private final userRepository userRepo;



    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not Found"));
        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPassword() == null ? "": user.getPassword())
                .authorities("ROLE_" + user.getRole().name())
                .build();
    }
}

//Approach A (what you have in your file):
//User stays a pure JPA entity (getters/setters only). CustomDetailservice calls userRepo.findByEmail(email)
//and copies getEmail(), getPassword(), and getRole() into org.springframework.security.core.userdetails.User.withUsername(...).build(),
//which is a UserDetails object.

//Approach B (what your theory note assumed):
//User itself has implements UserDetails, so loadUserByUsername can just return user;
//directly without calling .withUsername(...).build().


//
//Step-by-Step Flow for Your Current Code
//        -> AuthService calls authenticationManager.authenticate(...) with the login email and raw password.
//        -> DaoAuthenticationProvider calls customDetailservice.loadUserByUsername(email).
//        -> userRepo.findByEmail(email) queries your user table and returns your User entity (or throws UsernameNotFoundException).
//        -> org.springframework.security.core.userdetails.User.withUsername(user.getEmail()).password(...).authorities(...).build()
//           packages those entity values into the UserDetails contract DaoAuthenticationProvider expects.
//        -> DaoAuthenticationProvider compares the raw login password against userDetails.getPassword() using BCryptPasswordEncoder,
//           then returns an authenticated Authentication object back up.


//Why FInal
//locking the injected dependency reference
//userRepo is injected once via your constructor (this.userRepo = userRepo;), and final stops anything inside CustomDetailservice from
// accidentally reassigning it to another instance.
//also makes it obvious that CustomDetailservice cannot function without a userRepository