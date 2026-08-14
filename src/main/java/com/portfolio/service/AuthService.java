package com.portfolio.service;

import com.portfolio.dto.LoginRequest;
import com.portfolio.dto.JwtResponse;
import com.portfolio.security.CustomUserDetailsService;
import com.portfolio.security.JwtTokenProvider;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final CustomUserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            AuthenticationManager authenticationManager,
            JwtTokenProvider tokenProvider,
            CustomUserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder) {

        this.authenticationManager = authenticationManager;
        this.tokenProvider = tokenProvider;
        this.userDetailsService = userDetailsService;
        this.passwordEncoder = passwordEncoder;
    }

    public JwtResponse authenticateUser(LoginRequest loginRequest) {

        // TEMPORARY DIAGNOSTIC
        UserDetails userDetails =
                userDetailsService.loadUserByUsername(loginRequest.getEmail());

        boolean passwordMatches =
                passwordEncoder.matches(
                        loginRequest.getPassword(),
                        userDetails.getPassword()
                );

        System.out.println(
                "LOGIN DIAGNOSTIC - email=" + loginRequest.getEmail()
                        + ", passwordMatches=" + passwordMatches
                        + ", authorities=" + userDetails.getAuthorities()
        );

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getEmail(),
                        loginRequest.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        String jwt = tokenProvider.generateToken(authentication);

        User userPrincipal = (User) authentication.getPrincipal();

        String email = userPrincipal.getUsername();

        String role = userPrincipal.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .findFirst()
                .orElse("ROLE_ADMIN");

        return new JwtResponse(jwt, email, role);
    }
}
