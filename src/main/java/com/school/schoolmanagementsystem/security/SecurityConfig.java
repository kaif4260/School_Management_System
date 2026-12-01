
package com.school.schoolmanagementsystem.security;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.csrf.CsrfTokenRequestHandler;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.XorCsrfTokenRequestAttributeHandler;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.authentication.AuthenticationProvider;

import org.springframework.http.HttpStatus;

import java.util.function.Supplier;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationProvider authenticationProvider(
            CustomUserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder) {

        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(userDetailsService);

        provider.setPasswordEncoder(passwordEncoder);

        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationProvider authenticationProvider) {

        return new ProviderManager(authenticationProvider);
    }

    @Bean
    public HttpSessionSecurityContextRepository securityContextRepository() {
        HttpSessionSecurityContextRepository repository =
                new HttpSessionSecurityContextRepository();

        repository.setAllowSessionCreation(true);

        return repository;
    }

    @Bean
    public CookieCsrfTokenRepository csrfTokenRepository() {
        CookieCsrfTokenRepository repository =
                CookieCsrfTokenRepository.withHttpOnlyFalse();

        repository.setCookiePath("/");
        repository.setCookieName("XSRF-TOKEN");
        repository.setHeaderName("X-XSRF-TOKEN");

        return repository;
    }

    @Bean
    public CsrfTokenRequestHandler csrfTokenRequestHandler() {
        return new SpaCsrfTokenRequestHandler();
    }



    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            HttpSessionSecurityContextRepository securityContextRepository,
            CookieCsrfTokenRepository csrfTokenRepository,
            CsrfTokenRequestHandler csrfTokenRequestHandler
    ) throws Exception {

        http
                .cors(cors -> {})

                .csrf(csrf -> csrf
                        .csrfTokenRepository(csrfTokenRepository)
                        .csrfTokenRequestHandler(csrfTokenRequestHandler)
                )

                .securityContext(context -> context
                        .securityContextRepository(securityContextRepository)
                )

                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                        .sessionFixation(fixation -> fixation.changeSessionId())
                )

                .logout(logout -> logout
                        .logoutUrl("/api/auth/logout")
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .deleteCookies("JSESSIONID", "XSRF-TOKEN")
                        .logoutSuccessHandler(
                                new HttpStatusReturningLogoutSuccessHandler(
                                        HttpStatus.NO_CONTENT
                                )
                        )
                )

                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint((request, response, authException) ->
                                response.sendError(HttpServletResponse.SC_UNAUTHORIZED)
                        )
                        .accessDeniedHandler((request, response, accessDeniedException) ->
                                response.sendError(HttpServletResponse.SC_FORBIDDEN)
                        )
                )

                .authorizeHttpRequests(auth -> auth

                        // Public authentication endpoints
                        .requestMatchers("/api/auth/login").permitAll()
                        .requestMatchers("/api/auth/register").permitAll()
                        .requestMatchers("/api/auth/csrf").permitAll()

                        // Current authenticated user
                        .requestMatchers("/api/auth/me").authenticated()
                        .requestMatchers("/api/auth/change-password").authenticated()

                        // Public published announcements
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/announcements/published",
                                "/api/announcements/published/**"
                        ).permitAll()

                        // Public announcement PDF downloads.
                        // Controller must verify publication status.
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/announcements/*/attachment/*"
                        ).permitAll()

                        // Security test endpoints
                        .requestMatchers("/api/security-test/admin")
                        .hasRole("ADMIN")

                        .requestMatchers("/api/security-test/teacher")
                        .hasAnyRole("ADMIN", "TEACHER")

                        .requestMatchers("/api/security-test/student")
                        .hasAnyRole("ADMIN", "STUDENT")

                        .requestMatchers("/api/security-test/all")
                        .authenticated()

                        // Student APIs
                        .requestMatchers(HttpMethod.POST, "/api/students")
                        .hasAnyRole("ADMIN", "TEACHER")

                        .requestMatchers(HttpMethod.GET, "/api/students/me")
                        .hasRole("STUDENT")

                        .requestMatchers(HttpMethod.GET, "/api/enrollments/me")
                        .hasRole("STUDENT")

                        .requestMatchers(HttpMethod.GET, "/api/students/**")
                        .hasAnyRole("ADMIN", "TEACHER")

                        .requestMatchers(HttpMethod.PUT, "/api/students/**")
                        .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.DELETE, "/api/students/**")
                        .hasRole("ADMIN")

                        // Teacher APIs
                        .requestMatchers(HttpMethod.POST, "/api/teachers")
                        .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.GET, "/api/teachers/**")
                        .hasAnyRole("ADMIN", "TEACHER")

                        .requestMatchers(HttpMethod.PUT, "/api/teachers/**")
                        .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.PATCH, "/api/teachers/**")
                        .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.DELETE, "/api/teachers/**")
                        .hasRole("ADMIN")

                        // Class APIs
                        .requestMatchers(HttpMethod.POST, "/api/classes")
                        .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.GET, "/api/classes/**")
                        .hasAnyRole("ADMIN", "TEACHER")

                        .requestMatchers(HttpMethod.PUT, "/api/classes/**")
                        .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.PATCH, "/api/classes/**")
                        .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.DELETE, "/api/classes/**")
                        .hasRole("ADMIN")

                        // Section APIs
                        .requestMatchers(HttpMethod.POST, "/api/sections")
                        .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.GET, "/api/sections/**")
                        .hasAnyRole("ADMIN", "TEACHER")

                        .requestMatchers(HttpMethod.PUT, "/api/sections/**")
                        .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.PATCH, "/api/sections/**")
                        .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.DELETE, "/api/sections/**")
                        .hasRole("ADMIN")

                        // Subject APIs
                        .requestMatchers(HttpMethod.POST, "/api/subjects")
                        .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.GET, "/api/subjects/**")
                        .authenticated()

                        .requestMatchers(HttpMethod.PUT, "/api/subjects/**")
                        .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.PATCH, "/api/subjects/**")
                        .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.DELETE, "/api/subjects/**")
                        .hasRole("ADMIN")

                        // Result publication
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/results/enrollment/*/examination/*/publish"
                        ).hasRole("ADMIN")

                        .requestMatchers(HttpMethod.GET, "/api/results/**")
                        .hasAnyRole("ADMIN", "TEACHER", "STUDENT")

                        // Student marks
                        .requestMatchers(HttpMethod.POST, "/api/student-marks")
                        .hasAnyRole("ADMIN", "TEACHER")

                        .requestMatchers(HttpMethod.PUT, "/api/student-marks/**")
                        .hasAnyRole("ADMIN", "TEACHER")

                        .requestMatchers(HttpMethod.DELETE, "/api/student-marks/**")
                        .hasRole("ADMIN")

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/student-marks/student/**"
                        ).hasAnyRole("ADMIN", "TEACHER", "STUDENT")

                        .requestMatchers(HttpMethod.GET, "/api/student-marks/**")
                        .hasAnyRole("ADMIN", "TEACHER")

                        // Everything else requires authentication
                        .anyRequest().authenticated()
                );

        return http.build();
    }

    /**
     * SPA CSRF handler.
     * Uses XOR protection for request attributes while allowing
     * the raw token from the XSRF-TOKEN cookie to be submitted
     * in the X-XSRF-TOKEN request header.
     */
    private static final class SpaCsrfTokenRequestHandler
            implements CsrfTokenRequestHandler {

        private final CsrfTokenRequestAttributeHandler plainHandler =
                new CsrfTokenRequestAttributeHandler();

        private final XorCsrfTokenRequestAttributeHandler xorHandler =
                new XorCsrfTokenRequestAttributeHandler();

        @Override
        public void handle(
                jakarta.servlet.http.HttpServletRequest request,
                jakarta.servlet.http.HttpServletResponse response,
                Supplier<CsrfToken> csrfToken) {

            xorHandler.handle(request, response, csrfToken);

            // Force generation of the token for the SPA cookie.
            csrfToken.get();
        }

        @Override
        public String resolveCsrfTokenValue(
                jakarta.servlet.http.HttpServletRequest request,
                CsrfToken csrfToken) {

            if (request.getHeader(csrfToken.getHeaderName()) != null) {
                return plainHandler.resolveCsrfTokenValue(request, csrfToken);
            }

            return xorHandler.resolveCsrfTokenValue(request, csrfToken);
        }
    }
}
