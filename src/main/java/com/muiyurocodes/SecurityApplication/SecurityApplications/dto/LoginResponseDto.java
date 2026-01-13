package com.muiyurocodes.SecurityApplication.SecurityApplications.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

//Outgoing response after login - related entities User+Session
//Why needed? Combines the access and refresh tokens from user and session entities
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponseDto {
    private Long id;
    private String accessToken;
    private String refreshToken;

}
