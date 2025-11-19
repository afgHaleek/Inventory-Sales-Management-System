package com.daoudz.InventoryApplication.repository.userRepository;

import com.daoudz.InventoryApplication.entity.user.Role;
import com.daoudz.InventoryApplication.entity.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    List<User> findByRoles(Set<Role> roles);
    Optional<User> findByVerificationToken_Token(String token);

    @Query("""
            SELECT u FROM User u WHERE (:keyword IS NULL OR LOWER(u.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%')))
            """)
    List<User> searchUsers(@Param("keyword") String keyword);
}
