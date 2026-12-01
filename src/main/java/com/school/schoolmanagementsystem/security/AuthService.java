
package com.school.schoolmanagementsystem.security;

import com.school.schoolmanagementsystem.security.dto.AuthResponseDTO;
import com.school.schoolmanagementsystem.security.dto.RegisterRequestDTO;
import com.school.schoolmanagementsystem.security.dto.LoginRequestDTO;
import com.school.schoolmanagementsystem.security.dto.CreateUserRequestDTO;
import com.school.schoolmanagementsystem.security.dto.ChangePasswordRequestDTO;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.server.ResponseStatusException;
import jakarta.servlet.http.HttpServletRequest;



@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    private final LoginRateLimiter loginRateLimiter;
    private final HttpServletRequest httpServletRequest;


    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            LoginRateLimiter loginRateLimiter,
            HttpServletRequest httpServletRequest) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.loginRateLimiter = loginRateLimiter;
        this.httpServletRequest = httpServletRequest;
    }

    // ADMIN creates TEACHER or STUDENT accounts
    @Transactional
    public AuthResponseDTO createUser(CreateUserRequestDTO request) {

        validateEmail(request.getEmail());
        validatePassword(request.getPassword());

        if (request.getRole() == null) {
            throw new IllegalArgumentException("Role is required");
        }

        if (request.getRole() == Role.ADMIN) {
            throw new IllegalArgumentException(
                    "Admin account cannot be created here"
            );
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException(
                    "Email is already registered"
            );
        }

        User user = new User();

        user.setEmail(request.getEmail().trim());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole());
        user.setEnabled(true);

        User saved = userRepository.save(user);

        return new AuthResponseDTO(
                saved.getId(),
                saved.getEmail(),
                saved.getRole(),
                null
        );
    }

    // Public registration: STUDENT only
    @Transactional
    public AuthResponseDTO register(RegisterRequestDTO request) {

        validateEmail(request.getEmail());
        validatePassword(request.getPassword());

        if (userRepository.existsByEmail(request.getEmail().trim())) {
            throw new IllegalArgumentException(
                    "Email is already registered"
            );
        }

        User user = new User();

        user.setEmail(request.getEmail().trim());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.STUDENT);
        user.setEnabled(true);

        User saved = userRepository.save(user);

        return new AuthResponseDTO(
                saved.getId(),
                saved.getEmail(),
                saved.getRole(),
                null
        );
    }

    // Authentication delegated to Spring Security
    public Authentication authenticate(LoginRequestDTO request) {

        String email = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        String key = email;

        if (loginRateLimiter.isBlocked(key)) {

            throw new RateLimitExceededException(
                    loginRateLimiter.getRemainingSeconds(key)
            );
        }

        try {

            UsernamePasswordAuthenticationToken authenticationToken =
                    new UsernamePasswordAuthenticationToken(
                            email,
                            request.getPassword()
                    );

            Authentication authentication =
                    authenticationManager.authenticate(authenticationToken);

            loginRateLimiter.recordSuccess(key);

            return authentication;

        } catch (AuthenticationException ex) {

            loginRateLimiter.recordFailure(key);

            if (loginRateLimiter.isBlocked(key)) {

                throw new RateLimitExceededException(
                        loginRateLimiter.getRemainingSeconds(key)
                );
            }

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid email or password."
            );
        }
    }

    // Change own password
    @Transactional
    public void changePassword(
            String email,
            ChangePasswordRequestDTO request) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Authenticated user account not found"
                        )
                );

        if (request.getCurrentPassword() == null
                || request.getCurrentPassword().isBlank()) {

            throw new IllegalArgumentException(
                    "Current password is required"
            );
        }

        if (request.getNewPassword() == null
                || request.getNewPassword().isBlank()) {

            throw new IllegalArgumentException(
                    "New password is required"
            );
        }

        if (!passwordEncoder.matches(
                request.getCurrentPassword(),
                user.getPassword())) {

            throw new IllegalArgumentException(
                    "Current password is incorrect"
            );
        }

        if (passwordEncoder.matches(
                request.getNewPassword(),
                user.getPassword())) {

            throw new IllegalArgumentException(
                    "New password must be different from current password"
            );
        }

        user.setPassword(
                passwordEncoder.encode(request.getNewPassword())
        );

        userRepository.save(user);
    }

    private void validateEmail(String email) {

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "Email is required"
            );
        }
    }

    private void validatePassword(String password) {

        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException(
                    "Password is required"
            );
        }
    }
}
