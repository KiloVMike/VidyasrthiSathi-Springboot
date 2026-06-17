package com.krishna.vidyarthisathi.service.impl;

import com.krishna.vidyarthisathi.dto.AssignmentDto;
import com.krishna.vidyarthisathi.entity.Assignment;
import com.krishna.vidyarthisathi.entity.User;
import com.krishna.vidyarthisathi.repository.AssignmentRepository;
import com.krishna.vidyarthisathi.repository.SubjectRepository;
import com.krishna.vidyarthisathi.repository.UserRepository;
import com.krishna.vidyarthisathi.service.AssignmentService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AssignmentServiceImpl implements AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final SubjectRepository subjectRepository;
    private final UserRepository userRepository;

    public AssignmentServiceImpl(AssignmentRepository assignmentRepository,
                                 SubjectRepository subjectRepository,
                                 UserRepository userRepository) {
        this.assignmentRepository = assignmentRepository;
        this.subjectRepository = subjectRepository;
        this.userRepository = userRepository;
    }

    @Override
    public Assignment createAssignment(AssignmentDto dto, Long teacherId) {
        Assignment assignment = new Assignment();
        assignment.setTitle(dto.getTitle());
        assignment.setDescription(dto.getDescription());
        assignment.setDueDate(dto.getDueDate());
        assignment.setStatus(dto.getStatus());
        assignment.setPriority(dto.getPriority());
        subjectRepository.findById(dto.getSubjectId()).ifPresent(assignment::setSubject);
        userRepository.findById(teacherId).ifPresent(assignment::setCreatedBy);
        if (dto.getAssignedToId() != null) {
            userRepository.findById(dto.getAssignedToId()).ifPresent(assignment::setAssignedTo);
        }
        return assignmentRepository.save(assignment);
    }

    @Override
    public Assignment updateAssignment(Long id, AssignmentDto dto) {
        Assignment assignment = assignmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Assignment not found with id: " + id));
        assignment.setTitle(dto.getTitle());
        assignment.setDescription(dto.getDescription());
        assignment.setDueDate(dto.getDueDate());
        assignment.setPriority(dto.getPriority());
        subjectRepository.findById(dto.getSubjectId()).ifPresent(assignment::setSubject);
        return assignmentRepository.save(assignment);
    }

    @Override
    public void deleteAssignment(Long id) {
        assignmentRepository.deleteById(id);
    }

    @Override
    public Optional<Assignment> findById(Long id) {
        return assignmentRepository.findById(id);
    }

    @Override
    public List<Assignment> findAll() {
        return assignmentRepository.findAll();
    }

    @Override
    public Page<Assignment> searchAssignments(String search, String status, Long subjectId, Long teacherId, Pageable pageable) {
        return assignmentRepository.searchAssignments(search, status, subjectId, teacherId, pageable);
    }

    @Override
    public Page<Assignment> findStudentAssignments(Long studentId, String search, String status, Long subjectId, Pageable pageable) {
        return assignmentRepository.findStudentAssignments(studentId, search, status, subjectId, pageable);
    }

    @Override
    public long count() {
        return assignmentRepository.count();
    }

    @Override
    public long countByCreatedBy(Long teacherId) {
        return assignmentRepository.countByCreatedById(teacherId);
    }

    @Override
    public long countByStatus(String status) {
        return assignmentRepository.countByStatus(status);
    }

    @Override
    public long countByStudentIdAndStatus(Long studentId, String status) {
        return assignmentRepository.countByStudentIdOrAssignedToAllAndStatus(studentId, status);
    }

    @Override
    public List<Assignment> findBySubjectId(Long subjectId) {
        return assignmentRepository.findBySubjectId(subjectId);
    }

    @Override
    public void updateStatus(Long id, String status) {
        assignmentRepository.findById(id).ifPresent(a -> {
            a.setStatus(status);
            assignmentRepository.save(a);
        });
    }

    @Override
    public void submitAssignment(Long id, String submissionFile) {
        assignmentRepository.findById(id).ifPresent(a -> {
            a.setSubmissionFile(submissionFile);
            a.setStatus("SUBMITTED");
            assignmentRepository.save(a);
        });
    }
}
