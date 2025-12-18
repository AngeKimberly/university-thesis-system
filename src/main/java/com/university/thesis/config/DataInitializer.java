package com.university.thesis.config;

import com.university.thesis.model.Department;
import com.university.thesis.model.Role;
import com.university.thesis.model.Thesis;
import com.university.thesis.model.User;
import com.university.thesis.repository.DepartmentRepository;
import com.university.thesis.repository.RoleRepository;
import com.university.thesis.repository.ThesisRepository;
import com.university.thesis.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

/**
 * Data initializer that creates roles, users, departments, and thesis records on application startup.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final ThesisRepository thesisRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (roleRepository.count() == 0) {
            log.info("Initializing database with seed data...");

            // Create Roles
            Role adminRole = createOrGetRole("ADMIN");
            Role studentRole = createOrGetRole("STUDENT");
            log.info("Created roles: ADMIN, STUDENT");

            // Create Departments
            Department dept1 = createOrGetDepartment("Software Engineering");
            Department dept2 = createOrGetDepartment("Networking and Security");
            Department dept2 = createOrGetDepartment("Information Management");
            log.info("Created departments: Software Engineering, Networking and Security, Information Management");

            // Create Admin User
            User adminUser = createOrGetUser(
                    "admin@university.edu",
                    passwordEncoder.encode("admin123"),
                    adminRole,
                    dept1
            );
            log.info("Created admin user: admin@university.edu (password: admin123)");

            // Create Student User
            User studentUser = createOrGetUser(
                    "student@university.edu",
                    passwordEncoder.encode("student123"),
                    studentRole,
                    dept2
            );
            log.info("Created student user: student@university.edu");

            // Create 10 dummy Theses for pagination visibility
            createDummyTheses(adminUser, studentUser);
            
            log.info("Database initialization completed successfully!");
            log.info("Total roles: {}, Total users: {}, Total departments: {}, Total theses: {}",
                    roleRepository.count(), userRepository.count(), 
                    departmentRepository.count(), thesisRepository.count());
        } else {
            log.info("Database already initialized. Skipping seed data creation.");
        }
    }

    private Role createOrGetRole(String roleName) {
        return roleRepository.findByName(roleName)
                .orElseGet(() -> {
                    Role role = new Role();
                    role.setName(roleName);
                    return roleRepository.save(role);
                });
    }

    private Department createOrGetDepartment(String deptName) {
        return departmentRepository.findAll().stream()
                .filter(d -> d.getName().equals(deptName))
                .findFirst()
                .orElseGet(() -> {
                    Department dept = new Department();
                    dept.setName(deptName);
                    return departmentRepository.save(dept);
                });
    }

    private User createOrGetUser(String email, String password, Role role, Department department) {
        return userRepository.findByEmail(email)
                .orElseGet(() -> {
                    User user = new User();
                    user.setEmail(email);
                    user.setPassword(password);
                    user.set2faEnabled(false);
                    user.setTwoFactorSecret(null);
                    user.setDepartment(department);
                    Set<Role> roles = new HashSet<>();
                    roles.add(role);
                    user.setRoles(roles);
                    return userRepository.save(user);
                });
    }

    private void createDummyTheses(User adminUser, User studentUser) {
        if (thesisRepository.count() > 0) {
            log.info("Theses already exist. Skipping thesis creation.");
            return;
        }

        String[] thesisTitles = {
                "Machine Learning Applications in Healthcare",
                "Sustainable Energy Solutions for Urban Environments",
                "Blockchain Technology in Financial Systems",
                "Artificial Intelligence for Autonomous Vehicles",
                "Cybersecurity in Cloud Computing",
                "Quantum Computing Algorithms and Applications",
                "Internet of Things (IoT) in Smart Cities",
                "Data Mining Techniques for Big Data Analytics",
                "Neural Networks for Image Recognition",
                "Distributed Systems Architecture and Design"
        };

        String[] abstracts = {
                "This thesis explores the application of machine learning algorithms in healthcare systems, focusing on early disease detection and patient care optimization. The research demonstrates significant improvements in diagnostic accuracy and treatment recommendations.",
                "An in-depth analysis of renewable energy integration in urban settings, examining solar and wind power systems. The study proposes innovative solutions for reducing carbon footprint while maintaining energy efficiency in metropolitan areas.",
                "A comprehensive study on implementing blockchain technology in financial systems to enhance security, transparency, and efficiency. The research examines various use cases including cryptocurrency, smart contracts, and decentralized finance.",
                "This thesis investigates the use of artificial intelligence in developing autonomous vehicle systems. The research covers perception, decision-making, and control algorithms for self-driving cars.",
                "An analysis of cybersecurity challenges and solutions in cloud computing environments. The study explores encryption methods, access control mechanisms, and threat detection systems.",
                "A detailed examination of quantum computing algorithms and their potential applications in solving complex computational problems. The research includes quantum algorithms for optimization and cryptography.",
                "This thesis explores IoT applications in smart city infrastructure, including traffic management, waste management, and energy distribution systems. The study evaluates the impact on urban living quality.",
                "A comprehensive analysis of data mining techniques applied to big data analytics. The research covers clustering, classification, and association rule mining algorithms for large-scale datasets.",
                "This thesis focuses on neural network architectures for image recognition tasks. The study compares convolutional neural networks, recurrent neural networks, and transformer models.",
                "An investigation into distributed systems architecture and design patterns. The research covers microservices, load balancing, fault tolerance, and scalability strategies."
        };

        String[] statuses = {"DRAFT", "DRAFT", "PENDING", "PENDING", "PENDING", "PUBLISHED", "PUBLISHED", "DRAFT", "PENDING", "PUBLISHED"};

        for (int i = 0; i < 10; i++) {
            User author = (i % 2 == 0) ? studentUser : adminUser;
            Thesis thesis = new Thesis(thesisTitles[i], abstracts[i], author);
            thesis.setStatus(statuses[i]);
            thesisRepository.save(thesis);
        }

        log.info("Created 10 dummy theses for pagination visibility");
    }
}

