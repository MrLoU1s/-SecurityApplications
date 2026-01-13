package com.muiyurocodes.SecurityApplication.SecurityApplications.controllers;

import com.muiyurocodes.SecurityApplication.SecurityApplications.dto.LoginDto;
import com.muiyurocodes.SecurityApplication.SecurityApplications.dto.LoginResponseDto;
import com.muiyurocodes.SecurityApplication.SecurityApplications.dto.SignUpDto;
import com.muiyurocodes.SecurityApplication.SecurityApplications.dto.UserDto;
import com.muiyurocodes.SecurityApplication.SecurityApplications.entities.Session;
import com.muiyurocodes.SecurityApplication.SecurityApplications.services.AuthService;
import com.muiyurocodes.SecurityApplication.SecurityApplications.services.SessionService;
import com.muiyurocodes.SecurityApplication.SecurityApplications.services.UserService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;

//Email/password login → AuthController -> AuthService -> JwtService
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserService userService;
    private final AuthService authService;
    private final SessionService sessionService;

    @Value("${deploy.env}")
    private String deployEnv;

    @PostMapping("/signup")
    public ResponseEntity<UserDto> signUp(@RequestBody SignUpDto signUpDto){
        UserDto userDto = userService.signUp(signUpDto);
        return ResponseEntity.ok(userDto);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(@RequestBody LoginDto loginDto, HttpServletRequest request, HttpServletResponse response){
        LoginResponseDto loginResponseDto = authService.login(loginDto);

        //stores the refresh token inside a cookie
        Cookie cookie =  new Cookie("refreshToken", loginResponseDto.getRefreshToken());
        //makes sure that cookie is only accessible to Http requests and not json scripts
        cookie.setHttpOnly(true);
        //when development is set to production, the cookie is stores in HTTP secure, which offers encryption
        cookie.setSecure("production".equals(deployEnv));
        response.addCookie(cookie);

        return ResponseEntity.ok(loginResponseDto);
    }

    //the annotation maps the method to handle HTTP Post requests to refresh URL
    @PostMapping("/refresh")
    // Defines method signature, returns ResponseEntity wrapping LoginResponseDTO(has fields like accessToken, refreshToken)
    //It injects the HttpServletRequest to access incoming request details from the cookie
    public ResponseEntity<LoginResponseDto> refresh(HttpServletRequest request){
        //Stream chain responsible for extracting refresh token
        //It gets all cookies from the request as an array then converts to stream for processing
        String refreshToken = Arrays.stream(request.getCookies())
                //this filters the stream to only cookies names "refresh token"
                .filter(cookie->"refreshToken".equals(cookie.getName()))
                //gets the first matching cookie
                .findFirst()
                //if the cookie is present map it to its value
                .map(Cookie::getValue)
                //handles missing token gracefully
                .orElseThrow(()-> new AuthenticationServiceException("Refresh token not found inside the Cookies"));
        //Calls an Injected AUthService method and passes the extracted token and gets back a DTO
        LoginResponseDto loginResponseDto = authService.refreshToken(refreshToken);
        //ends the method and invokes a response
        return ResponseEntity.ok(loginResponseDto);

    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request, HttpServletResponse response){
        // extract the refresh token from the cookies
        String refreshToken = Arrays.stream(request.getCookies())
                .filter(cookie -> "refreshToken".equals(cookie.getName()))
                .findFirst()
                .map(Cookie::getValue)
                .orElseThrow(() -> new AuthenticationServiceException("Refresh token not found inside the Cookies"));

        // delete the session
        sessionService.deleteSession(refreshToken);

        // clear the cookie
        Cookie cookie = new Cookie("refreshToken", null);
        cookie.setHttpOnly(true);
        cookie.setSecure("production".equals(deployEnv));
        cookie.setMaxAge(0);
        response.addCookie(cookie);

        return ResponseEntity.ok().build();
    }
}
