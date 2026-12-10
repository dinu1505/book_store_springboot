
package com.bookhaven.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.bookhaven.model.Users;

@Repository
public interface UserRepository extends JpaRepository<Users, Long> {

    Optional<Users> findByEmail(String email);

    boolean existsByEmail(String email);

    // Search users by name or email
    List<Users> findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
            String name, String email);

    // Find all suspended users
    List<Users> findBySuspendedTrue();

    // Find all active users
    List<Users> findBySuspendedFalse();

}
