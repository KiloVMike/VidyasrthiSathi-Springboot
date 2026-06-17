package com.krishna.vidyarthisathi.service;

import com.krishna.vidyarthisathi.dto.UserRegistrationDto;
import com.krishna.vidyarthisathi.entity.User;

import java.util.Optional;

public interface UserService {
    User register(UserRegistrationDto registrationDto);
    Optional<User> findByEmail(String email);
    long countByRoleName(String roleName);
}
