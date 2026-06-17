package com.krishna.vidyarthisathi.service.impl;

import com.krishna.vidyarthisathi.dto.UserRegistrationDto;
import com.krishna.vidyarthisathi.entity.Role;
import com.krishna.vidyarthisathi.entity.StudentProfile;
import com.krishna.vidyarthisathi.entity.TeacherProfile;
import com.krishna.vidyarthisathi.entity.User;
import com.krishna.vidyarthisathi.repository.RoleRepository;
import com.krishna.vidyarthisathi.repository.StudentProfileRepository;
import com.krishna.vidyarthisathi.repository.TeacherProfileRepository;
import com.krishna.vidyarthisathi.repository.UserRepository;
import com.krishna.vidyarthisathi.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final StudentProfileRepository studentProfileRepository;
    private final TeacherProfileRepository teacherProfileRepository;

    public UserServiceImpl(UserRepository userRepository,
                           RoleRepository roleRepository,
                           PasswordEncoder passwordEncoder,
                           StudentProfileRepository studentProfileRepository,
                           TeacherProfileRepository teacherProfileRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.studentProfileRepository = studentProfileRepository;
        this.teacherProfileRepository = teacherProfileRepository;
    }

    @Override
    @Transactional
    public User register(UserRegistrationDto dto) {
        User user = new User();
        user.setFullName(dto.getFullName());
        user.setEmail(dto.getEmail());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        Role role = roleRepository.findByName(dto.getRole())
                .orElseThrow(() -> new RuntimeException("Role not found: " + dto.getRole()));
        user.setRole(role);
        user.setEnabled(true);
        user = userRepository.save(user);

        if (role.getName().equals("ROLE_STUDENT")) {
            studentProfileRepository.save(new StudentProfile(user));
        } else if (role.getName().equals("ROLE_TEACHER")) {
            teacherProfileRepository.save(new TeacherProfile(user));
        }

        return user;
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Override
    public long countByRoleName(String roleName) {
        return userRepository.findAll().stream()
                .filter(u -> u.getRole().getName().equals(roleName))
                .count();
    }
}
