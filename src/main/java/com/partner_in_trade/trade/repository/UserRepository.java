package com.partner_in_trade.trade.repository;

import com.partner_in_trade.trade.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    /**
     * Find user by email address
     * @param email the email to search for
     * @return Optional containing the user if found
     */
    Optional<User> findByEmail(String email);
    
    /**
     * Check if user exists by email
     * @param email the email to check
     * @return true if user exists, false otherwise
     */
    boolean existsByEmail(String email);
    
    /**
     * Find user by name (case-insensitive)
     * @param name the name to search for
     * @return Optional containing the user if found
     */
    @Query("SELECT u FROM User u WHERE LOWER(u.name) = LOWER(:name)")
    Optional<User> findByNameIgnoreCase(@Param("name") String name);
    
    /**
     * Count users with email containing the given domain
     * @param domain the email domain to search for
     * @return count of users with that domain
     */
    @Query("SELECT COUNT(u) FROM User u WHERE u.email LIKE %:domain%")
    long countByEmailDomain(@Param("domain") String domain);
}