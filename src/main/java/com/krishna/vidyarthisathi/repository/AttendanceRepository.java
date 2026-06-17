package com.krishna.vidyarthisathi.repository;

import com.krishna.vidyarthisathi.entity.Attendance;
import com.krishna.vidyarthisathi.entity.Subject;
import com.krishna.vidyarthisathi.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    List<Attendance> findByStudentId(Long studentId);
    Optional<Attendance> findByStudentAndSubject(User student, Subject subject);
    List<Attendance> findBySubjectId(Long subjectId);
}
