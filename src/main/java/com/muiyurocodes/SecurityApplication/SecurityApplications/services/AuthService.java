package com.muiyurocodes.SecurityApplication.SecurityApplications.services;

import com.muiyurocodes.SecurityApplication.SecurityApplications.dto.LoginDto;
import com.muiyurocodes.SecurityApplication.SecurityApplications.dto.LoginResponseDto;
import com.muiyurocodes.SecurityApplication.SecurityApplications.dto.SessionRequestDto;
import com.muiyurocodes.SecurityApplication.SecurityApplications.repositories.SessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import org.springframework.security.web.server.authentication.RegisterSessionServerAuthenticationSuccessHandler;
import org.springframework.stereotype.Service;
import com.muiyurocodes.SecurityApplication.SecurityApplications.entities.User;


//AuthService is invoked by controller on route /login and /refresh.
//AuthService authenticates credentials using AuthenticationManager and then calls the JwtService to validate users.
@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserService userService;
    private final SessionService sessionService;

    //method 1: login
    public LoginResponseDto login(LoginDto loginDto) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginDto.getEmail(), loginDto.getPassword())
        );

        User user = (User) authentication.getPrincipal();
        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);
        
        //generate a new session
        SessionRequestDto sessionRequestDto = SessionRequestDto.builder()
                .id(user.getId())
                .refreshToken(refreshToken)
                .build();
        sessionService.generateNewSession(sessionRequestDto);

        return new LoginResponseDto(user.getId(), accessToken, refreshToken);
    }

    //method 2: User trying to refresh and generate a new access token
    public LoginResponseDto refreshToken(String refreshToken) {
        //checks whether the token retrieved is valid or not
        Long userId = jwtService.getUserIdFromToken(refreshToken);
        sessionService.validateSession(refreshToken);
        User user = userService.getUserById(userId);

        String accessToken = jwtService.generateAccessToken(user);
        return new LoginResponseDto(user.getId(), accessToken, refreshToken);
    }
}
