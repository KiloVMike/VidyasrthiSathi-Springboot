package com.krishna.vidyarthisathi.config;

import com.krishna.vidyarthisathi.entity.Role;
import com.krishna.vidyarthisathi.entity.User;
import com.krishna.vidyarthisathi.repository.RoleRepository;
import com.krishna.vidyarthisathi.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(RoleRepository roleRepository,
                           UserRepository userRepository,
                           PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        // Create roles if they do not exist
        if (roleRepository.count() == 0) {
            List<Role> roles = List.of(
                new Role("ROLE_ADMIN"),
                new Role("ROLE_TEACHER"),
                new Role("ROLE_STUDENT")
            );
            roleRepository.saveAll(roles);
            System.out.println("Default roles created.");
        }

        // Create default admin user if no users exist
        if (userRepository.count() == 0) {
            Role adminRole = roleRepository.findByName("ROLE_ADMIN")
                    .orElseThrow(() -> new RuntimeException("Admin role not found"));

            User admin = new User();
            admin.setFullName("System Admin");
            admin.setEmail("admin@vidyarthisathi.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole(adminRole);
            admin.setEnabled(true);
            userRepository.save(admin);
            System.out.println("Default admin user created: admin@vidyarthisathi.com / admin123");
        }
    }
}
