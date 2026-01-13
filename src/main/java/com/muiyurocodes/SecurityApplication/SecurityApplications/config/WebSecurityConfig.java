package com.muiyurocodes.SecurityApplication.SecurityApplications.config;

import com.muiyurocodes.SecurityApplication.SecurityApplications.entities.enums.Permissions;
import com.muiyurocodes.SecurityApplication.SecurityApplications.filters.JwtAuthFilter;
//import com.muiyurocodes.SecurityApplication.SecurityApplications.handlers.OAuth2SuccessHandler;
import com.muiyurocodes.SecurityApplication.SecurityApplications.handlers.OAuth2SuccessHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import static com.muiyurocodes.SecurityApplication.SecurityApplications.entities.enums.Roles.ADMIN;
import static com.muiyurocodes.SecurityApplication.SecurityApplications.entities.enums.Roles.CREATOR;


//WebSecurityConfig is responsible for wiring the custom logic into Spring's Security Lifecycle
//It defines what's public and what is protected
//Orchestrates the filter chain.
@Configuration
//Imports the WebSecurityConfigurations which creates the central FilterChainProxy.It'll look for SecurityFilterChain beans to know how to protect the request
@EnableWebSecurity

//require this annotation in order to inject the oAuth2SuccessHandler bean into the WebSecurityConfig
@RequiredArgsConstructor

public class WebSecurityConfig {
    //OAuth2SuccessHandler - post-OAuth2 login hook to mint tokens, set cookies, and redirect.
    //JwtAuthFilter -has the OncePerRequestFilter that extracts/validates JWt and sets the SecurityContext
    private final JwtAuthFilter jwtAuthFilter;

    private final OAuth2SuccessHandler oAuth2SuccessHandler;

    //this is a central list of public end points
    //error is exposed by Spring Boot for error pages.
    //auth/** likely contains login/refresh endpoints you expose.
    // home.html is a static landing page.
    private static final String[] publicRoutes = {
            "/error", "/auth/**", "/home.html"
    };

    //Spring expects one or more SecurityFilterChain beans. The FilterChainProxy queries these in order to decide which chain matches the request.
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
        //authorizeHttpRequests activates the AuthorizationFilter with matcher rules i.e., bypass authentication of any requests matching /error, /auth/**, /home.html
        httpSecurity
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(publicRoutes).permitAll()
                        .requestMatchers(HttpMethod.GET, "/posts/**").permitAll()
                        //Write to posts is restricted
                        //.requestMatchers("/posts/**").hasRole(ADMIN.name())
                        .requestMatchers(HttpMethod.POST, "/posts/**")
                        //hasAnyRole automatically prefixes "ROLE_"
                        .hasAnyRole(ADMIN.name(), CREATOR.name())
                        //if none of the previous match, auth is required.
                        .requestMatchers(HttpMethod.POST, "/posts/**")
                        .hasAnyAuthority(Permissions.POST_CREATE.name())
                        .requestMatchers(HttpMethod.GET, "/posts/**")
                        .hasAnyAuthority(Permissions.POST_VIEW.name())
                        .requestMatchers(HttpMethod.PUT, "/posts/**")
                        .hasAnyAuthority(Permissions.POST_UPDATE.name())
                        .anyRequest().authenticated())

                //Security settings
                //disables CSRF protection. Why? Jwt is stateless (When using the Authorization: Bearer header), therefore there is no need for a stateful CSRF protection.
                .csrf(csrfConfig -> csrfConfig.disable()) // For stateless JWT
                //tells Spring not to store the SecurityContext in the session, each request must authenticate itself via JWT
                .sessionManagement(sessionConfig -> sessionConfig
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                //This positions the jwtAuthFilter before the  username/password auth filter
                //for valid tokens, the filter will build an Authentication and put it into SecurityContextHolder, which will then be used by downstream authorization rules.
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
                //Turns on OAuth2 login with custom success handling
                .oauth2Login(oauth2Config-> oauth2Config
                        .failureUrl("/login?error=true")
                        //this success handler will get all the token and from that point we can register the user
                                .successHandler(oAuth2SuccessHandler)
                );


        //finalizes the SecurityFilterChain bean
        return httpSecurity.build();
    }

    //enables the framework-configured manager injectable into controllers
    @Bean
    AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
