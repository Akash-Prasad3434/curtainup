package com.cfs.BMS.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

// What login/register return: the token plus safe user info (no password)
@Getter
@AllArgsConstructor
public class AuthResponse {
    private Long id;
    private String name;
    private String email;
    private String role;
    private String token;
}
