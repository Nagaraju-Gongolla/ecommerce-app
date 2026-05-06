package com.buynest.dto.user;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JwtResponse {
    private String token;
    private String type;
    private String userId;
    private String email;
    private String firstName;
    private String lastName;
    private long expiresIn;

    public JwtResponse(String token, String userId, String email, long expiresIn) {
        this.token = token;
        this.type = "Bearer";
        this.userId = userId;
        this.email = email;
        this.expiresIn = expiresIn;
    }
}
