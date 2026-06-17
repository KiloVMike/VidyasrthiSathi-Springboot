package com.krishna.vidyarthisathi.repository;

import com.krishna.vidyarthisathi.entity.Assignment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {

    Optional<Assignment> findByExternalId(String externalId);

    List<Assignment> findBySubjectId(Long subjectId);

    List<Assignment> findByCreatedById(Long teacherId);

    List<Assignment> findByAssignedToIdOrAssignedToIsNull(Long studentId);

    long countByCreatedById(Long teacherId);

    long countByStatus(String status);

    long countByAssignedToIdAndStatus(Long studentId, String status);

    @Query("SELECT COUNT(a) FROM Assignment a WHERE (a.assignedTo.id = :studentId OR a.assignedTo IS NULL) AND a.status = :status")
    long countByStudentIdOrAssignedToAllAndStatus(@Param("studentId") Long studentId, @Param("status") String status);

    @Query("SELECT a FROM Assignment a WHERE " +
           "(:search IS NULL OR LOWER(a.title) LIKE LOWER(CONCAT('%', :search, '%'))) " +
           "AND (:status IS NULL OR a.status = :status) " +
           "AND (:subjectId IS NULL OR a.subject.id = :subjectId) " +
           "AND (:teacherId IS NULL OR a.createdBy.id = :teacherId)")
    Page<Assignment> searchAssignments(@Param("search") String search,
                                       @Param("status") String status,
                                       @Param("subjectId") Long subjectId,
                                       @Param("teacherId") Long teacherId,
                                       Pageable pageable);

    @Query("SELECT a FROM Assignment a WHERE " +
           "(a.assignedTo.id = :studentId OR a.assignedTo IS NULL) " +
           "AND (:search IS NULL OR LOWER(a.title) LIKE LOWER(CONCAT('%', :search, '%'))) " +
           "AND (:status IS NULL OR a.status = :status) " +
           "AND (:subjectId IS NULL OR a.subject.id = :subjectId)")
    Page<Assignment> findStudentAssignments(@Param("studentId") Long studentId,
                                            @Param("search") String search,
                                            @Param("status") String status,
                                            @Param("subjectId") Long subjectId,
                                            Pageable pageable);
}
