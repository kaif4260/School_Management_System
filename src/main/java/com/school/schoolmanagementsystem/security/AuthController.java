package com.school.schoolmanagementsystem.security;

import com.school.schoolmanagementsystem.security.dto.AuthResponseDTO;
import com.school.schoolmanagementsystem.security.dto.LoginRequestDTO;
import com.school.schoolmanagementsystem.security.dto.RegisterRequestDTO;
import com.school.schoolmanagementsystem.security.dto.UserProfileResponseDTO;
import com.school.schoolmanagementsystem.security.dto.ChangePasswordRequestDTO;

import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.web.csrf.CsrfToken;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final UserRepository userRepository;

    private final SecurityContextRepository securityContextRepository =
            new HttpSessionSecurityContextRepository();

    public AuthController(
            AuthService authService,
            UserRepository userRepository) {

        this.authService = authService;
        this.userRepository = userRepository;
    }

    @GetMapping("/csrf")
    public CsrfToken csrf(CsrfToken csrfToken) {
        return csrfToken;
    }

    // CURRENT USER
    @GetMapping("/me")
    public UserProfileResponseDTO getCurrentUser(
            Authentication authentication) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Authenticated user not found"
                        )
                );

        return new UserProfileResponseDTO(
                user.getId(),
                user.getEmail(),
                user.getRole()
        );
    }

    // CHANGE PASSWORD
    @PutMapping("/change-password")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> changePassword(
            @Valid @RequestBody ChangePasswordRequestDTO request,
            Authentication authentication) {

        authService.changePassword(authentication.getName(), request);

        return ResponseEntity.noContent().build();
    }

    // REGISTER STUDENT
    @PostMapping("/register")
    public AuthResponseDTO register(
            @Valid @RequestBody RegisterRequestDTO request) {

        return authService.register(request);
    }

    // SESSION LOGIN
    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(
            @Valid @RequestBody LoginRequestDTO request,
            HttpServletRequest httpServletRequest,
            HttpServletResponse httpServletResponse) {

        Authentication authentication = authService.authenticate(request);

        // Create a session and rotate its session ID
        httpServletRequest.getSession(true);
        httpServletRequest.changeSessionId();

        SecurityContext securityContext =
                SecurityContextHolder.createEmptyContext();

        securityContext.setAuthentication(authentication);

        SecurityContextHolder.setContext(securityContext);

        // Persist authentication in the HTTP session
        securityContextRepository.saveContext(
                securityContext,
                httpServletRequest,
                httpServletResponse
        );

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Authenticated user not found"
                        )
                );

        return ResponseEntity.ok(
                new AuthResponseDTO(
                        user.getId(),
                        user.getEmail(),
                        user.getRole(),
                        null
                )
        );
    }
}