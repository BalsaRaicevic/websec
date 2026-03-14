package com.example.websecurity.facade;

import com.example.websecurity.api.dto.AuthenticationRequest;
import com.example.websecurity.api.dto.AuthenticationResponse;
import com.example.websecurity.persistence.UserRepository;
import com.example.websecurity.security.JwtService;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthenticationFacade {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtService jwtService;

    public AuthenticationResponse authenticate(@NotNull AuthenticationRequest request) {
        log.info("Authentication Facade: Authenticating user: {}", request.getEmail());

  
        var user = userRepository.findByEmail(request.getEmail()).orElse(null);

  
        if (user != null && user.getLockoutUntil() != null && user.getLockoutUntil().isAfter(LocalDateTime.now())) {
            throw new RuntimeException("Nalog je zaključan. Pokušajte ponovo kasnije.");
        }

        try {
          
            authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );

     
            if (user != null) {
                user.setFailedAttempts(0);
                user.setLockoutUntil(null);
                userRepository.save(user);
            }

        } catch (BadCredentialsException e) {
         
            if (user != null) {
                int attempts = user.getFailedAttempts() + 1;
                user.setFailedAttempts(attempts);
                if (attempts >= 3) {
                    user.setLockoutUntil(LocalDateTime.now().plusSeconds(120));
                }
                userRepository.save(user);
            }
     
            throw new BadCredentialsException("Neispravan email ili lozinka.");
        }

     
        var accessToken = jwtService.generateAccessToken(user);
        return AuthenticationResponse.builder().accessToken(accessToken).build();
    }
}
