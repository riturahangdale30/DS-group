
package com.dsgroup.dsgroup.config;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
public class SecurityConfig {

    @Value("${app.admin.username}")
    private String adminUsername;

    @Value("${app.admin.password}")
    private String adminPassword;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            .cors(Customizer.withDefaults())

            .csrf(csrf -> csrf.disable())

            .authorizeHttpRequests(auth -> auth

                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                // Public admission enquiry
                .requestMatchers(HttpMethod.POST, "/api/enquiries")
                .permitAll()

                // Admin only: Enquiries
                .requestMatchers(HttpMethod.GET, "/api/enquiries/**")
                .hasRole("ADMIN")

                .requestMatchers(HttpMethod.DELETE, "/api/enquiries/**")
                .hasRole("ADMIN")

                .requestMatchers(HttpMethod.PUT, "/api/enquiries/**")
                .hasRole("ADMIN")

                // Admin: Create Student Account
                .requestMatchers(HttpMethod.POST, "/api/students/admin/create/**")
                .hasRole("ADMIN")

                // NEW: Admin Student Accounts List
                .requestMatchers(HttpMethod.GET, "/api/students/admin/accounts")
                .hasRole("ADMIN")

                // NEW: Admin Resend Student Email
                .requestMatchers(HttpMethod.POST, "/api/students/admin/resend/**")
                .hasRole("ADMIN")

                // Student login and logout
                .requestMatchers(HttpMethod.POST, "/api/students/login")
                .permitAll()

                .requestMatchers(HttpMethod.POST, "/api/students/logout")
                .permitAll()

                // Student session checked in controller
                .requestMatchers(HttpMethod.GET, "/api/students/profile")
                .permitAll()

                .requestMatchers(HttpMethod.GET, "/api/students/my-enquiry")
                .permitAll()

                .requestMatchers(HttpMethod.POST, "/api/students/change-password")
                .permitAll()

                // Block all other endpoints
                .anyRequest().denyAll()
            )

            .httpBasic(Customizer.withDefaults());

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(
    List.of(
        "https://ds-group-six.vercel.app",
        "http://127.0.0.1:5500"
    )
);

        configuration.setAllowedMethods(
            List.of("GET", "POST", "PUT", "DELETE", "OPTIONS")
        );

        configuration.setAllowedHeaders(
            List.of("Authorization", "Content-Type")
        );

        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
            new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(
            PasswordEncoder passwordEncoder) {

        UserDetails admin = User.builder()
                .username(adminUsername)
                .password(passwordEncoder.encode(adminPassword))
                .roles("ADMIN")
                .build();

        return new InMemoryUserDetailsManager(admin);
    }
}
