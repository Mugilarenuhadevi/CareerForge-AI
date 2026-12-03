package com.mugila.ai_resume_screening_system.repository;

import com.mugila.ai_resume_screening_system.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    User findByEmail(String email);

    boolean existsByEmail(String email);

    long countByRole(String role);

    List<User> findByRole(String role);
}
