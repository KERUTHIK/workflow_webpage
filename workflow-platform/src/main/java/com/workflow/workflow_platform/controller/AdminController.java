package com.workflow.workflow_platform.controller;

import com.workflow.workflow_platform.dto.EmployeeResponse;
import com.workflow.workflow_platform.dto.ManagerWithEmployeesResponse;
import com.workflow.workflow_platform.entity.User;
import com.workflow.workflow_platform.repository.UserRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin")
public class AdminController {

    private final UserRepository userRepository;

    public AdminController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/managers")
    public List<ManagerWithEmployeesResponse> getAllManagersWithEmployees() {

        List<User> managers = userRepository.findByRole(User.Role.MANAGER);

        return managers.stream()
                .map(manager -> {

                    List<User> employees =
                            userRepository.findByManagerId(manager.getId());

                    return ManagerWithEmployeesResponse.builder()
                            .managerId(manager.getId())
                            .managerName(manager.getName())
                            .managerEmail(manager.getEmail())
                            .employees(
                                    employees.stream()
                                            .map(emp -> EmployeeResponse.builder()
                                                    .id(emp.getId())
                                                    .name(emp.getName())
                                                    .email(emp.getEmail())
                                                    .build())
                                            .toList()
                            )
                            .build();
                })
                .toList();
    }


}
