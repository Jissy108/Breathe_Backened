package com.example.Breathe.DTOS;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class LoginRequest {
    @NotBlank
    @Email
    private String email;
    @NotBlank
    @Size(min=4, message="Enter min 4 characters")
    private String password;
}
//Jo insaan login kare just once validate the data then auth karenge