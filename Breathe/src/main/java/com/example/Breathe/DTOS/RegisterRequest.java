package com.example.Breathe.DTOS;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;


@Getter @Setter
public class RegisterRequest {
    @NotBlank
    private String name;
    @Email
    @NotBlank
    private String email;
    @NotBlank
    @Size(min=4, message="Enter min 4 characters")
    private String password;


}
//Responsible for: Validating new-account sign-up input
//user se jo validate karna hai vo fields