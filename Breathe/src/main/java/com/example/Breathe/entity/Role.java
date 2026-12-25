package com.example.Breathe.entity;

public enum Role {
    USER,
    ADMIN
   }



//    An enum (enumeration) is a special Java type that defines a fixed, closed set of named constants—meaning a variable can only take one of those exact values, not arbitrary strings or random numbers.
//-> Type safety at compile time = If you write user.setRole(Role.ADMN) (typo), the compiler fails immediately instead of letting "ADMN" silently sneak into your database or JWT claims.
//-> Autocomplete & refactoring = Your IDE lists USER and ADMIN directly, and renaming/searching usages across AuthService, SecurityConfig, and DTOs is safe.
//-> Self-documenting contracts = Reading AuthProvider.GOOGLE is immediately clear compared to magic strings like "google" or magic numbers like 1.
//-> Switch / guard checks = Compilers and analyzers can warn you if you forget to handle a branch in a switch statement.

//Why create an enum instead of a plain String?
//-> Plain String allows casing/spelling drift ("user", "USER", "User ", "ADMIN ") and forces defensive parsing everywhere.
//-> In JPA with @Enumerated(EnumType.STRING), you still get readable text in MySQL ("USER", "GOOGLE") while keeping strict Java types in your code.
//-> Note: for Role in Spring Security, keep in mind authorities often use ROLE_ prefixes (e.g., ROLE_USER)—so decide clearly whether your enum maps directly or via a helper/authority mapper.