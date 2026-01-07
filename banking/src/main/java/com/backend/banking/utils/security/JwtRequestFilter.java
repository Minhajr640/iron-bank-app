package com.backend.banking.utils.security;

import java.io.IOException;
import java.util.ArrayList;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;


// The request filter intercepts incoming requests to validate the JWT token before they reach the controller.
// The authorization is included as part of the HTTP requests header.
//OncePerRequestFilter is a built-in Spring class for filters. It ensures the filter runs once and if validated,
// it automatically applies it to all other requests.
@Component
public class JwtRequestFilter extends OncePerRequestFilter {
    
    private JwtGenerator jwtGenerator;
    public JwtRequestFilter(JwtGenerator jwtGenerator) {
        this.jwtGenerator = jwtGenerator;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        final String authorizationHandler = request.getHeader("Authorization");  // extract the token from header

        Integer olBankingId = null;
        String jwtToken = null;
            //authorization string starts with "Bearer "
        if (authorizationHandler != null && authorizationHandler.startsWith("Bearer ")) { 
            jwtToken = authorizationHandler.substring(7); // extract all the chars that come after bearer and whitespace " "
            try {
                olBankingId = jwtGenerator.extractOlBankingId(jwtToken);
            } catch (Exception e) {
                System.out.println("Unable to validate requestor.");
            }
        }

        //checks if olBankingId is successfully extracted
        // "SecurityContextHolder.getContext().getAuthentication() == null" - this part of if statement verifies user isn't already authenticated.
        if(olBankingId != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            if(!jwtGenerator.isTokenExpired(jwtToken)) {
                UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken =
                    new UsernamePasswordAuthenticationToken(olBankingId, null, new ArrayList<>());
                usernamePasswordAuthenticationToken
                    .setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(usernamePasswordAuthenticationToken); //saving the authentication in security context
            }
        }
        filterChain.doFilter(request, response);
    }
}
