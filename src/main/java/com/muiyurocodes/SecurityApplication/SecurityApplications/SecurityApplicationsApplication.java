package com.muiyurocodes.SecurityApplication.SecurityApplications;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SecurityApplicationsApplication {

	public static void main(String[] args) {
		SpringApplication.run(SecurityApplicationsApplication.class, args);
	}

}



//flow between the AuthController, AuthService, JwtService:
//1. This is for email/password login (AuthService path)
/*AuthController -> AuthService:  Post/ login using email and password
* AuthService -> AuthService:  AuthenticationManager.authenticate()  - validate credentials
* AuthService -> JwtService: generateAccessToken(user)
* AuthService -> JwtService: generateRefreshToken(user)
* JwtService -> AuthService: tokens
* AuthService -> AuthController: LoginResponseDto(access, refresh)
* AuthController -> Client: 200 OK
 */

//2. API call with Bearer token - JwtAuthFilter
/*Client -> JwtAuthFilter : GET /api/posts (Authorization: Bearer )
*JwtAuthFilter -> JwtService :  getUserIdFromToken(token)
*JwtService -> JwtAuthFilter :  userId
* JwtAuthFilter -> UserService :  loadUsersById(userId)
* UserService -> JwtAuthFilter :  User + authorities
* JwtAuthFilter -> SecurityContext :  setAuthentication(UsernamePasswordAuthenticationToken)
* JwtAuthFilter -> Controller : filterChain.doFilter()
* Controller -> Client : 200 OK
 */

//3.  OAuth2 login success (OAuth2SuccessHandler path)
/* Browser -> OAuth2Login : /oauth2/authorization/google
OAuth2Login  -> OAuth2Login : Provider authenticates user
OAuth2Login  ->  OAuthSuccessHandler : onAuthenticationSuccess()
OAuthSuccessHandler -> JwtService : generateAccessToken(user)
OAuthSuccessHandler -> JwtService : generateRefreshToken(user)
OAuthSuccessHandler -> Browser : Set-Cookie: refreshToken;  Redirect ?access=...
 */