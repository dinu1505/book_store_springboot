
package com.bookhaven.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.bookhaven.model.Users;
import com.bookhaven.repository.UserRepository;

@Configuration
public class SuperAdminInitializer {

    @Bean
    public CommandLineRunner createSuperAdmin(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            String superAdminEmail = "superadmin@bookhaven.com";

            // Check whether SUPER_ADMIN already exists
            if (userRepository.existsByEmail(superAdminEmail)) {

                System.out.println("SUPER_ADMIN account already exists.");

            } else {

                Users superAdmin = new Users();

                superAdmin.setName("BookHaven Super Admin");
                superAdmin.setEmail(superAdminEmail);

                // Set an encoded password
                superAdmin.setPassword(
                    passwordEncoder.encode("ChangeMe@123")
                );

                superAdmin.setRole("SUPER_ADMIN");

                userRepository.save(superAdmin);

                System.out.println("SUPER_ADMIN account created successfully.");
            }
        };
    }
}
