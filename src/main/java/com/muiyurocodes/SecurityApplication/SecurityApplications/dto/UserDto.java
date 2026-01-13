package com.muiyurocodes.SecurityApplication.SecurityApplications.dto;

import lombok.Data;
//Used when returning public user info
//Why needed? It excludes sensitive info like passwords
// related to User
@Data
public class UserDto {
    private Long id;
    private String email;
    private String name;

}
