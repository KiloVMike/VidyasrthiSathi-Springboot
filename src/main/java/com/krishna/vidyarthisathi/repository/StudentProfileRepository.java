package com.krishna.vidyarthisathi.repository;

import com.krishna.vidyarthisathi.entity.StudentProfile;
import com.krishna.vidyarthisathi.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StudentProfileRepository extends JpaRepository<StudentProfile, Long> {
    Optional<StudentProfile> findByUser(User user);
    Optional<StudentProfile> findByUserId(Long userId);
}
