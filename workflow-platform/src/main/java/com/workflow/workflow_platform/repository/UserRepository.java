package com.workflow.workflow_platform.repository;

import com.workflow.workflow_platform.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    List<User> findByManagerId(Long managerId);

    List<User> findByManager(User manager);

    List<User> findByRole(User.Role role);

}
