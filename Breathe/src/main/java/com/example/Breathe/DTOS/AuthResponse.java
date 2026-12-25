package com.example.Breathe.DTOS;

import lombok.Getter;

@Getter
public class AuthResponse {
    private String acessToken;
    private String refreshToken;
    private String tokenType = "Bearer";
    public AuthResponse(String a, String r){
        this.acessToken = a;
        this.refreshToken = r;
        this.tokenType ="Bearer";
    }

}
