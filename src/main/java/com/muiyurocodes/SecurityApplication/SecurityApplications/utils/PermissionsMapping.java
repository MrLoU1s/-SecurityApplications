package com.muiyurocodes.SecurityApplication.SecurityApplications.utils;


import com.muiyurocodes.SecurityApplication.SecurityApplications.entities.enums.Permissions;
import com.muiyurocodes.SecurityApplication.SecurityApplications.entities.enums.Roles;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import javax.management.relation.Role;

import java.security.Permission;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static com.muiyurocodes.SecurityApplication.SecurityApplications.entities.enums.Permissions.*;
import static com.muiyurocodes.SecurityApplication.SecurityApplications.entities.enums.Roles.*;

public class PermissionsMapping {

    private static final Map<Roles, Set<Permissions>> map = Map.of(
            USER, Set.of(USER_VIEW, POST_VIEW),
            CREATOR, Set.of(POST_CREATE, USER_UPDATE, POST_UPDATE),
            ADMIN, Set.of(POST_CREATE, POST_DELETE, POST_UPDATE, POST_VIEW, USER_DELETE, USER_CREATE)
    );

    //This will return the permissions related to a particular user role
    public static Set<SimpleGrantedAuthority> getAuthoritiesForRole(Roles roles){
        return map.get(roles).stream()
                .map(permissions -> new SimpleGrantedAuthority(permissions.name()))
                .collect(Collectors.toSet());

    }


}
