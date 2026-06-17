package com.krishna.vidyarthisathi.service;

import com.krishna.vidyarthisathi.entity.Attendance;
import com.krishna.vidyarthisathi.entity.Subject;
import com.krishna.vidyarthisathi.entity.User;

import java.util.List;
import java.util.Optional;

public interface AttendanceService {
    Attendance saveOrUpdate(Long studentId, Long subjectId, int totalClasses, int attendedClasses);
    List<Attendance> getStudentAttendance(Long studentId);
    List<Attendance> getSubjectAttendance(Long subjectId);
    Optional<Attendance> findByStudentAndSubject(Long studentId, Long subjectId);
    double getStudentAttendancePercentage(Long studentId);
}
