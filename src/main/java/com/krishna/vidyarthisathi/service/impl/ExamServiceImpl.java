package com.krishna.vidyarthisathi.service.impl;

import com.krishna.vidyarthisathi.entity.Exam;
import com.krishna.vidyarthisathi.entity.Mark;
import com.krishna.vidyarthisathi.entity.User;
import com.krishna.vidyarthisathi.repository.ExamRepository;
import com.krishna.vidyarthisathi.repository.MarkRepository;
import com.krishna.vidyarthisathi.repository.UserRepository;
import com.krishna.vidyarthisathi.service.ExamService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ExamServiceImpl implements ExamService {

    private final ExamRepository examRepository;
    private final MarkRepository markRepository;
    private final UserRepository userRepository;

    public ExamServiceImpl(ExamRepository examRepository,
                           MarkRepository markRepository,
                           UserRepository userRepository) {
        this.examRepository = examRepository;
        this.markRepository = markRepository;
        this.userRepository = userRepository;
    }

    @Override
    public Exam createExam(Exam exam) {
        return examRepository.save(exam);
    }

    @Override
    public Exam updateExam(Long id, Exam exam) {
        Exam e = examRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Exam not found"));
        e.setExamName(exam.getExamName());
        e.setSubject(exam.getSubject());
        e.setExamDate(exam.getExamDate());
        e.setMaxMarks(exam.getMaxMarks());
        e.setSemester(exam.getSemester());
        return examRepository.save(e);
    }

    @Override
    public void deleteExam(Long id) {
        examRepository.deleteById(id);
    }

    @Override
    public Optional<Exam> findById(Long id) {
        return examRepository.findById(id);
    }

    @Override
    public List<Exam> findAll() {
        return examRepository.findAll();
    }

    @Override
    public Page<Exam> searchExams(String search, Integer semester, Pageable pageable) {
        return examRepository.searchExams(search, semester, pageable);
    }

    @Override
    public long count() {
        return examRepository.count();
    }

    @Override
    public Mark addMark(Long examId, Long studentId, int obtainedMarks) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new RuntimeException("Exam not found"));
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        Optional<Mark> existing = markRepository.findByStudentIdAndExamId(studentId, examId);
        Mark mark;
        if (existing.isPresent()) {
            mark = existing.get();
            mark.setObtainedMarks(obtainedMarks);
        } else {
            mark = new Mark();
            mark.setExam(exam);
            mark.setStudent(student);
            mark.setObtainedMarks(obtainedMarks);
        }
        return markRepository.save(mark);
    }

    @Override
    public Mark updateMark(Long markId, int obtainedMarks) {
        Mark mark = markRepository.findById(markId)
                .orElseThrow(() -> new RuntimeException("Mark not found"));
        mark.setObtainedMarks(obtainedMarks);
        return markRepository.save(mark);
    }

    @Override
    public List<Mark> getMarksForExam(Long examId) {
        return markRepository.findByExamId(examId);
    }

    @Override
    public List<Mark> getMarksForStudent(Long studentId) {
        return markRepository.findByStudentId(studentId);
    }

    @Override
    public Optional<Mark> getMark(Long studentId, Long examId) {
        return markRepository.findByStudentIdAndExamId(studentId, examId);
    }
}
