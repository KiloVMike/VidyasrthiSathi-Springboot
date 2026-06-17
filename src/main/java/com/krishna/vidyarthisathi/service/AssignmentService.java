package com.krishna.vidyarthisathi.service;

import com.krishna.vidyarthisathi.dto.AssignmentDto;
import com.krishna.vidyarthisathi.entity.Assignment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface AssignmentService {
    Assignment createAssignment(AssignmentDto dto, Long teacherId);
    Assignment updateAssignment(Long id, AssignmentDto dto);
    void deleteAssignment(Long id);
    Optional<Assignment> findById(Long id);
    List<Assignment> findAll();
    Page<Assignment> searchAssignments(String search, String status, Long subjectId, Long teacherId, Pageable pageable);
    Page<Assignment> findStudentAssignments(Long studentId, String search, String status, Long subjectId, Pageable pageable);
    long count();
    long countByCreatedBy(Long teacherId);
    long countByStatus(String status);
    long countByStudentIdAndStatus(Long studentId, String status);
    List<Assignment> findBySubjectId(Long subjectId);
    void updateStatus(Long id, String status);
    void submitAssignment(Long id, String submissionFile);
}
