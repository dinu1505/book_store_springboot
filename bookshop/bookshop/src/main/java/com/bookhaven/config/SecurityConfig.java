
package com.bookhaven.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final SuspensionFilter suspensionFilter;

    public SecurityConfig(SuspensionFilter suspensionFilter) {
        this.suspensionFilter = suspensionFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http

            .authorizeHttpRequests(auth -> auth

                // SUPER_ADMIN pages
                .requestMatchers("/super-admin/**")
                .hasRole("SUPER_ADMIN")

                // ADMIN pages
                .requestMatchers("/admin/**")
                .hasRole("ADMIN")

                // Public pages
                .requestMatchers(
                    "/",
                    "/books",
                    "/books/**",
                    "/books/search",
                    "/categories",
                    "/about",
                    "/login",
                    "/register",
                    "/account-suspended",
                    "/contact",
                    "/css/**",
                    "/js/**",
                    "/images/**"
                ).permitAll()

                // Other pages require login
                .anyRequest().authenticated()
            )

            // Suspension filter
            .addFilterAfter(
                suspensionFilter,
                UsernamePasswordAuthenticationFilter.class
            )

            // Login configuration
            .formLogin(form -> form

                .loginPage("/login")
                .loginProcessingUrl("/login")
                .usernameParameter("username")
                .passwordParameter("password")
                .defaultSuccessUrl("/", true)

                // Handle expired suspended accounts
                .failureHandler((request, response, exception) -> {

                    if (exception instanceof LockedException) {
                        response.sendRedirect(
                            request.getContextPath() + "/login?locked"
                        );
                    } else {
                        response.sendRedirect(
                            request.getContextPath() + "/login?error"
                        );
                    }
                })

                .permitAll()
            )

            // Logout configuration
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            );

        return http.build();
    }
}
