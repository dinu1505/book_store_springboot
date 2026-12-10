
package com.bookhaven.service;

import java.time.LocalDateTime;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.bookhaven.model.Users;
import com.bookhaven.repository.UserRepository;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        Users user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                    new UsernameNotFoundException("Customer not found!"));

        // Check whether the suspension period has expired
        boolean accountLocked = false;

        if ("CUSTOMER".equalsIgnoreCase(user.getRole())
                && user.isSuspended()) {

            if (user.getSuspendedAt() == null) {
                accountLocked = true;

            } else {
                LocalDateTime expiryDate =
                        user.getSuspendedAt().plusDays(2);

                accountLocked =
                        !LocalDateTime.now().isBefore(expiryDate);
            }
        }

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPassword())
                .roles(user.getRole())
                .accountLocked(accountLocked)
                .build();
    }
}
