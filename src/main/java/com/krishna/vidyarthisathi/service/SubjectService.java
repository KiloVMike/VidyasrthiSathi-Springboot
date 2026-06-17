package com.krishna.vidyarthisathi.service;

import com.krishna.vidyarthisathi.dto.SubjectDto;
import com.krishna.vidyarthisathi.entity.Subject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface SubjectService {
    Subject createSubject(SubjectDto dto);
    Subject updateSubject(Long id, SubjectDto dto);
    void deleteSubject(Long id);
    Optional<Subject> findById(Long id);
    List<Subject> findAll();
    List<Subject> findBySemester(Integer semester);
    Page<Subject> searchSubjects(String search, Integer semester, Pageable pageable);
    long count();
    List<Subject> findByFacultyId(Long facultyId);
}
