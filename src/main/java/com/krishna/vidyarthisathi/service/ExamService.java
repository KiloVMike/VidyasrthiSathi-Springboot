package com.krishna.vidyarthisathi.service;

import com.krishna.vidyarthisathi.entity.Exam;
import com.krishna.vidyarthisathi.entity.Mark;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface ExamService {
    Exam createExam(Exam exam);
    Exam updateExam(Long id, Exam exam);
    void deleteExam(Long id);
    Optional<Exam> findById(Long id);
    List<Exam> findAll();
    Page<Exam> searchExams(String search, Integer semester, Pageable pageable);
    long count();

    Mark addMark(Long examId, Long studentId, int obtainedMarks);
    Mark updateMark(Long markId, int obtainedMarks);
    List<Mark> getMarksForExam(Long examId);
    List<Mark> getMarksForStudent(Long studentId);
    Optional<Mark> getMark(Long studentId, Long examId);
}
