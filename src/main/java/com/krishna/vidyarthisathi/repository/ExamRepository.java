package com.krishna.vidyarthisathi.repository;

import com.krishna.vidyarthisathi.entity.Exam;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ExamRepository extends JpaRepository<Exam, Long> {
    List<Exam> findBySubjectId(Long subjectId);
    List<Exam> findBySemester(Integer semester);
    long countBySemester(Integer semester);

    @Query("SELECT e FROM Exam e WHERE " +
           "(:search IS NULL OR LOWER(e.examName) LIKE LOWER(CONCAT('%', :search, '%'))) " +
           "AND (:semester IS NULL OR e.semester = :semester)")
    Page<Exam> searchExams(@Param("search") String search,
                           @Param("semester") Integer semester,
                           Pageable pageable);
}
