
package com.bookhaven.config;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Set;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.bookhaven.model.Users;
import com.bookhaven.repository.UserRepository;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class SuspensionFilter extends OncePerRequestFilter {

    private final UserRepository userRepository;

    public SuspensionFilter(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        // Continue normally if the user is not logged in
        if (authentication == null ||
                !authentication.isAuthenticated() ||
                authentication.getName().equals("anonymousUser")) {

            filterChain.doFilter(request, response);
            return;
        }

        Users user = userRepository.findByEmail(authentication.getName())
                .orElse(null);

        // Apply restrictions only to suspended customers
        if (user == null ||
                !user.isSuspended() ||
                !"CUSTOMER".equalsIgnoreCase(user.getRole())) {

            filterChain.doFilter(request, response);
            return;
        }

        String path = request.getServletPath();

        // Suspension expires after two days
        boolean suspensionExpired =
                user.getSuspendedAt() == null ||
                !LocalDateTime.now().isBefore(
                        user.getSuspendedAt().plusDays(2));

        // Allow only these pages during the restricted period
        Set<String> allowedPaths = Set.of(
                "/",
                "/change-password",
                "/my-orders",
                "/account-suspended",
                "/logout",
                "/error"
        );

        boolean allowed =
                allowedPaths.contains(path) ||
                path.startsWith("/my-orders/") ||
                path.startsWith("/complaints") ||
                path.startsWith("/css/") ||
                path.startsWith("/js/") ||
                path.startsWith("/images/");

        // After two days, only the suspension message page is accessible
        if (suspensionExpired) {

            if (!path.equals("/account-suspended") &&
                    !path.startsWith("/css/") &&
                    !path.startsWith("/js/") &&
                    !path.startsWith("/images/") &&
                    !path.equals("/logout")) {

                response.sendRedirect("/account-suspended");
                return;
            }

        } else if (!allowed) {

            response.sendRedirect("/account-suspended");
            return;
        }

        filterChain.doFilter(request, response);
    }
}
