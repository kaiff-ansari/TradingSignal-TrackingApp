package com.trading.trackingSignalApp.security.response;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class LoginResponse {

    private Long id;
    private String jwtToken;
    private String email;
    private String name;

    public LoginResponse(Long id, String name, String email, String jwtToken) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.jwtToken = jwtToken;
    }
    public LoginResponse(Long id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }
}