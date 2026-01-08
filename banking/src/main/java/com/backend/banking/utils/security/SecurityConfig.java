package com.backend.banking.utils.security;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.security.config.Customizer;


//This class is meant to set up all the checkpoints requests go through before reaching the controller
//Registers the filter chain with spring security
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private JwtRequestFilter jwtRequestFilter;

    public SecurityConfig(JwtRequestFilter jwtRequestFilter) {
        this.jwtRequestFilter = jwtRequestFilter;
    }



    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())               //Disabling CSRF -- Cross site request forgery* 
            .cors(Customizer.withDefaults())            //Enable CORS since my frontend is sending request from a different origin(port 5173)
            .authorizeHttpRequests(auth -> auth         //setting up the CORS filter
                .requestMatchers("/ironbank/onlinebankingprofile/create").permitAll()   //Exposing public requests
                .requestMatchers("/ironbank/onlinebanking/login").permitAll()
                .requestMatchers("/ironbank/accounts/new").permitAll()
                .requestMatchers("/ironbank/submitform").permitAll()
                .requestMatchers("/ironbank/onlinebanking/findprofile").permitAll()
                .requestMatchers("/ironbank/accounts/transactions/**").permitAll()
                .anyRequest().authenticated()
            )
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)) //stateless- server wont store the sessions
            .addFilterBefore(jwtRequestFilter, UsernamePasswordAuthenticationFilter.class); // Adding my jwtRequestFilter before the username & 
        return http.build();                                                                // password filter which is springs default security filter.
    }

    //Setting up CORS communication rules
    @Bean 
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:5173"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        return new UrlBasedCorsConfigurationSource() {{
            registerCorsConfiguration("/**", config);
        }};
    } 
}
