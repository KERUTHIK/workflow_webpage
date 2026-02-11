package com.workflow.workflow_platform.controller;

import com.workflow.workflow_platform.dto.LoginRequest;
import com.workflow.workflow_platform.dto.RegisterRequest;
import com.workflow.workflow_platform.entity.User;
import com.workflow.workflow_platform.repository.UserRepository;
import com.workflow.workflow_platform.security.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/auth")
public class AuthController {

    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;


    public AuthController(UserRepository userRepository,
                          PasswordEncoder passwordEncoder,
                          JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/register")
    public User register(@RequestBody RegisterRequest request) {

        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("User already exists");
        }

        // Convert role safely (case insensitive)
        User.Role role = User.Role.valueOf(request.getRole().toUpperCase());

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(role);
        user.setStatus(User.Status.ACTIVE);

        // 🔹 If EMPLOYEE → must assign manager
        if (role == User.Role.EMPLOYEE) {

            if (request.getManagerId() == null) {
                throw new RuntimeException("Employee must have a manager");
            }

            User manager = userRepository.findById(request.getManagerId())
                    .orElseThrow(() -> new RuntimeException("Manager not found"));

            if (manager.getRole() != User.Role.MANAGER) {
                throw new RuntimeException("Assigned user is not a manager");
            }

            user.setManager(manager);
        }

        return userRepository.save(user);
    }

    @PostMapping("/login")
    public String login(@RequestBody LoginRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }

        return jwtUtil.generateToken(user.getEmail(), user.getRole().name());
    }

    @GetMapping("/encode/{password}")
    public String encode(@PathVariable String password) {
        return passwordEncoder.encode(password);
    }

}
