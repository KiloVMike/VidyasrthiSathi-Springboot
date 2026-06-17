package com.krishna.vidyarthisathi.repository;

import com.krishna.vidyarthisathi.entity.TeacherProfile;
import com.krishna.vidyarthisathi.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TeacherProfileRepository extends JpaRepository<TeacherProfile, Long> {
    Optional<TeacherProfile> findByUser(User user);
    Optional<TeacherProfile> findByUserId(Long userId);
}
