package com.muiyurocodes.SecurityApplication.SecurityApplications.handlers;

import com.muiyurocodes.SecurityApplication.SecurityApplications.entities.User;
import com.muiyurocodes.SecurityApplication.SecurityApplications.repositories.UserRepository;
import com.muiyurocodes.SecurityApplication.SecurityApplications.services.JwtService;
import com.muiyurocodes.SecurityApplication.SecurityApplications.services.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Slf4j
@Component
@RequiredArgsConstructor
public class OAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler{

    private final UserService userService;
    private final JwtService jwtService;

    @Value("${deploy.env}")
    private String deployEnv;

    @Override
    public  void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                         Authentication authentication) throws IOException, ServletException{

    OAuth2AuthenticationToken token = (OAuth2AuthenticationToken) authentication;
    DefaultOAuth2User oAuth2User = (DefaultOAuth2User) token.getPrincipal();

    String email = oAuth2User.getAttribute("email");

    User user = userService.getUserByEmail(email);

    if(user == null){
        User newUser = User.builder()
                .name(oAuth2User.getAttribute("name"))
                .email(email)
                .build();
        user = userService.save(newUser);
    }

    String accessToken = jwtService.generateAccessToken(user);
    String refreshToken = jwtService.generateRefreshToken(user);

    //setting the token inside cookies
        Cookie cookie =  new Cookie("refreshToken", refreshToken);
        //makes sure that cookie is only accessible to Http requests and not json scripts
        cookie.setHttpOnly(true);
        //when development is set to production, the cookie is stores in HTTP secure, which offers encryption
        cookie.setSecure("production".equals(deployEnv));
        response.addCookie(cookie);

        String frontEndUrl = "http://localhost:8080/home.html?token="+accessToken;

        //getRedirectStrategy().sendRedirect(request, response,frontEndUrl);
        response.sendRedirect(frontEndUrl);
    }
}