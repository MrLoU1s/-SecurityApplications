package com.muiyurocodes.SecurityApplication.SecurityApplications.filters;

import com.muiyurocodes.SecurityApplication.SecurityApplications.entities.User;
import com.muiyurocodes.SecurityApplication.SecurityApplications.services.JwtService;
import com.muiyurocodes.SecurityApplication.SecurityApplications.services.UserService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.io.IOException;

//Normal API with Authorization: Bearer → JwtAuthFilter → JwtService → Controller.
//JwtAuthFilter finds a Bearer token, it calls a JwtService to verify and parse and then set the security context.
@Component
@RequiredArgsConstructor
//OncePerRequestFilter ensures that my logic runs once per request in the security filter chain.
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserService userService;


    //delegates exceptions thrown inside the filter to Spring's exception resolution mechanism to craft an HTTP response.
    @Autowired
    @Qualifier("handlerExceptionResolver")
    private HandlerExceptionResolver handlerExceptionResolver;


    //request - the current Http request
    //response - the currrent Http response
    //filterchain - remaining chain of filters to pass control after your work
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        try {
            //skips id no header, or it doesn't start with Bearer
            //reads the Authorization header from the HTTP request.
            final String requestTokenHeader = request.getHeader("Authorization");
            //In case there is no Authorization header or doesn't start with Bearer, treat the request as having no JWT to process - just let it flow to the next filter as if there is no token present
            if (requestTokenHeader == null || !requestTokenHeader.startsWith("Bearer")) {
                filterChain.doFilter(request, response);
                return;
            }

            //Extracts the token part from the header by splitting the string at Bearer and taking the second piece(index 1)
           // String token = requestTokenHeader.split("Bearer")[1];
            //Extracts token by removing bearer and leading spaces with nothing then trim/extract any remaining spaces
            String token  = requestTokenHeader.replace("Bearer ","" ).trim();


            //At this point we have already extracted the raw JWT string from the Authorization header.
            //Asks JWT to parse the JWT and return the user's id
            Long userId = jwtService.getUserIdFromToken(token);


            //this avoids overwriting an already-authenticated context.
            if (userId != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                //loads the application using the id obtained from the token.
                User user = userService.getUserById(userId);
                //Creates a Spring Security authentication object representing a successfully authenticated user, the credentials are null because we are not storing any raw credentials.
                UsernamePasswordAuthenticationToken authenticationToken =
                        new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
                //here the web specific details are attached to the authentication e.g, remote address, session id...by building them from the current request
                authenticationToken.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                );
                //stores the newly created authentication in the thread-local SecurityContext
                //at this point the filter chain, downstream components...see the user as authenticated.
                SecurityContextHolder.getContext().setAuthentication(authenticationToken);
            }
            //this passes control to the next filter chain and then finally eventually my controller
            filterChain.doFilter(request, response);
        }catch (Exception ex){
            //translates the exception into a HTTP response, status code + body according to the configuration resolvers.
            handlerExceptionResolver.resolveException(request, response, null, ex);
        }
    }
}
