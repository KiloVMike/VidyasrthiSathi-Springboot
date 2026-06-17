package com.krishna.vidyarthisathi.service.impl;

import com.krishna.vidyarthisathi.dto.SubjectDto;
import com.krishna.vidyarthisathi.entity.Subject;
import com.krishna.vidyarthisathi.entity.User;
import com.krishna.vidyarthisathi.repository.SubjectRepository;
import com.krishna.vidyarthisathi.repository.UserRepository;
import com.krishna.vidyarthisathi.service.SubjectService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class SubjectServiceImpl implements SubjectService {

    private final SubjectRepository subjectRepository;
    private final UserRepository userRepository;

    public SubjectServiceImpl(SubjectRepository subjectRepository, UserRepository userRepository) {
        this.subjectRepository = subjectRepository;
        this.userRepository = userRepository;
    }

    @Override
    public Subject createSubject(SubjectDto dto) {
        Subject subject = new Subject();
        subject.setSubjectCode(dto.getSubjectCode());
        subject.setSubjectName(dto.getSubjectName());
        subject.setSemester(dto.getSemester());
        subject.setCredits(dto.getCredits());
        if (dto.getFacultyId() != null) {
            userRepository.findById(dto.getFacultyId()).ifPresent(subject::setFaculty);
        }
        return subjectRepository.save(subject);
    }

    @Override
    public Subject updateSubject(Long id, SubjectDto dto) {
        Subject subject = subjectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Subject not found with id: " + id));
        subject.setSubjectCode(dto.getSubjectCode());
        subject.setSubjectName(dto.getSubjectName());
        subject.setSemester(dto.getSemester());
        subject.setCredits(dto.getCredits());
        if (dto.getFacultyId() != null) {
            userRepository.findById(dto.getFacultyId()).ifPresent(subject::setFaculty);
        } else {
            subject.setFaculty(null);
        }
        return subjectRepository.save(subject);
    }

    @Override
    public void deleteSubject(Long id) {
        subjectRepository.deleteById(id);
    }

    @Override
    public Optional<Subject> findById(Long id) {
        return subjectRepository.findById(id);
    }

    @Override
    public List<Subject> findAll() {
        return subjectRepository.findAll();
    }

    @Override
    public List<Subject> findBySemester(Integer semester) {
        return subjectRepository.findBySemester(semester);
    }

    @Override
    public Page<Subject> searchSubjects(String search, Integer semester, Pageable pageable) {
        return subjectRepository.searchSubjects(search, semester, pageable);
    }

    @Override
    public long count() {
        return subjectRepository.count();
    }

    @Override
    public List<Subject> findByFacultyId(Long facultyId) {
        return subjectRepository.findByFacultyId(facultyId);
    }
}
