package com.muiyurocodes.SecurityApplication.SecurityApplications.dto;

import com.muiyurocodes.SecurityApplication.SecurityApplications.entities.enums.Permissions;
import com.muiyurocodes.SecurityApplication.SecurityApplications.entities.enums.Roles;
import com.muiyurocodes.SecurityApplication.SecurityApplications.entities.enums.Roles;
import lombok.Data;

import java.util.Set;
//Data for registering a new user
//Why needed? Accepts only the needed info for signup - no ID or sessions.
//related to User entity
@Data
public class SignUpDto {
    private String email;
    private String password;
    private String name;
    //not ideal method during production process
    private Set<Roles> roles;
    private Set<Permissions> permissions;

}
