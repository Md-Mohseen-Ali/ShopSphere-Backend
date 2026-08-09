package com.shopsphere.ai.repository;

import java.util.Optional; 
import org.springframework.data.jpa.repository.JpaRepository;
import com.shopsphere.ai.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.shopsphere.ai.enums.Role;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByPhoneNumber(String phoneNumber);
    Page<User> findByRole(Role role, Pageable pageable);
}