package com.krishna.vidyarthisathi.service.impl;

import com.krishna.vidyarthisathi.entity.Attendance;
import com.krishna.vidyarthisathi.entity.Subject;
import com.krishna.vidyarthisathi.entity.User;
import com.krishna.vidyarthisathi.repository.AttendanceRepository;
import com.krishna.vidyarthisathi.repository.SubjectRepository;
import com.krishna.vidyarthisathi.repository.UserRepository;
import com.krishna.vidyarthisathi.service.AttendanceService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AttendanceServiceImpl implements AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final UserRepository userRepository;
    private final SubjectRepository subjectRepository;

    public AttendanceServiceImpl(AttendanceRepository attendanceRepository,
                                 UserRepository userRepository,
                                 SubjectRepository subjectRepository) {
        this.attendanceRepository = attendanceRepository;
        this.userRepository = userRepository;
        this.subjectRepository = subjectRepository;
    }

    @Override
    public Attendance saveOrUpdate(Long studentId, Long subjectId, int totalClasses, int attendedClasses) {
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new RuntimeException("Subject not found"));

        Optional<Attendance> existing = attendanceRepository.findByStudentAndSubject(student, subject);
        Attendance attendance;
        if (existing.isPresent()) {
            attendance = existing.get();
            attendance.setTotalClasses(totalClasses);
            attendance.setAttendedClasses(attendedClasses);
        } else {
            attendance = new Attendance();
            attendance.setStudent(student);
            attendance.setSubject(subject);
            attendance.setTotalClasses(totalClasses);
            attendance.setAttendedClasses(attendedClasses);
        }
        return attendanceRepository.save(attendance);
    }

    @Override
    public List<Attendance> getStudentAttendance(Long studentId) {
        return attendanceRepository.findByStudentId(studentId);
    }

    @Override
    public List<Attendance> getSubjectAttendance(Long subjectId) {
        return attendanceRepository.findBySubjectId(subjectId);
    }

    @Override
    public Optional<Attendance> findByStudentAndSubject(Long studentId, Long subjectId) {
        User student = userRepository.findById(studentId).orElse(null);
        Subject subject = subjectRepository.findById(subjectId).orElse(null);
        if (student == null || subject == null) return Optional.empty();
        return attendanceRepository.findByStudentAndSubject(student, subject);
    }

    @Override
    public double getStudentAttendancePercentage(Long studentId) {
        List<Attendance> records = attendanceRepository.findByStudentId(studentId);
        int total = records.stream().mapToInt(Attendance::getTotalClasses).sum();
        int attended = records.stream().mapToInt(Attendance::getAttendedClasses).sum();
        if (total == 0) return 0.0;
        return Math.round((double) attended / total * 100.0 * 100.0) / 100.0;
    }
}
