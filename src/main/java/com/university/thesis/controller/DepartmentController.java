package com.university.thesis.controller;

import com.university.thesis.model.Department;
import com.university.thesis.repository.DepartmentRepository;
import com.university.thesis.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

/**
 * Controller for department management (Admin only).
 */
@Controller
@RequiredArgsConstructor
public class DepartmentController {

    private final DepartmentRepository departmentRepository;

    @GetMapping("/departments")
    public String listDepartments(Model model) {
        if (!SecurityUtil.hasRole("ADMIN")) {
            return "redirect:/dashboard";
        }

        List<Department> departments = departmentRepository.findAll();
        model.addAttribute("departments", departments);
        return "department-list";
    }
}

