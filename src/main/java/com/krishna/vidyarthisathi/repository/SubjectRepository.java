package com.krishna.vidyarthisathi.repository;

import com.krishna.vidyarthisathi.entity.Subject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SubjectRepository extends JpaRepository<Subject, Long> {

    List<Subject> findByFacultyId(Long facultyId);

    List<Subject> findBySemester(Integer semester);

    long countByFacultyId(Long facultyId);

    @Query("SELECT s FROM Subject s WHERE " +
           "(:search IS NULL OR LOWER(s.subjectName) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(s.subjectCode) LIKE LOWER(CONCAT('%', :search, '%'))) " +
           "AND (:semester IS NULL OR s.semester = :semester)")
    Page<Subject> searchSubjects(@Param("search") String search,
                                 @Param("semester") Integer semester,
                                 Pageable pageable);
}
