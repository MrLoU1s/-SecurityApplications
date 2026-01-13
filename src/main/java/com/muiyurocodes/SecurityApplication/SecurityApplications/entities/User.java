package com.muiyurocodes.SecurityApplication.SecurityApplications.entities;

import com.muiyurocodes.SecurityApplication.SecurityApplications.entities.enums.Permissions;
import com.muiyurocodes.SecurityApplication.SecurityApplications.entities.enums.Roles;

import com.muiyurocodes.SecurityApplication.SecurityApplications.utils.PermissionsMapping;
import jakarta.persistence.*;
import lombok.*;
import org.modelmapper.internal.bytebuddy.build.Plugin;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder

public class User implements UserDetails {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String email;
    @Getter
    private String password;
    private String name;

   //One user can have multiple role
    //roles will be stored as strings in database
    @Enumerated(EnumType.STRING)
    //tells JPA to create a separate table for this simple collection of data.
    //EAGER allows for the rows to be fetched instantly
    @ElementCollection(fetch = FetchType.EAGER)
    private Set<Roles> roles;

    @Enumerated(EnumType.STRING)
    @ElementCollection(fetch = FetchType.EAGER)
    private Set<Permissions> permissions;


    //bridges the roles to the Spring Security's internal authorisation system.
    //getAuthorities, are what kind of authorities this user will have/activities this user can perform
    public Collection<? extends GrantedAuthority> getAuthorities(){
        Set<SimpleGrantedAuthority> authorities = new HashSet<>();
        roles.forEach(
                role-> {
                    Set<SimpleGrantedAuthority> permissions = PermissionsMapping.getAuthoritiesForRole(role);
                    authorities.addAll(permissions);
                    authorities.add(new SimpleGrantedAuthority("ROLE_"+ role.name()));
                }

        );
//        permissions.forEach(
//                permission -> authorities.add(new SimpleGrantedAuthority(permission.name()))
//        );

        return authorities;
    }

    public String getUsername(){return this.email;}

}
