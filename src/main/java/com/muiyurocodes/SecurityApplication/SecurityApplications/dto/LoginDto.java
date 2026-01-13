package com.muiyurocodes.SecurityApplication.SecurityApplications.dto;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

//Incoming Login request (email+password)
//Why needed? ONly needed to authenticate no need for full user
@Data
public class LoginDto {
    String email;
    String password;
}
