package com.krishna.vidyarthisathi.repository;

import com.krishna.vidyarthisathi.entity.StudyMaterial;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface StudyMaterialRepository extends JpaRepository<StudyMaterial, Long> {
    List<StudyMaterial> findBySubjectId(Long subjectId);
    List<StudyMaterial> findByUploadedById(Long userId);

    @Query("SELECT m FROM StudyMaterial m WHERE " +
           "(:search IS NULL OR LOWER(m.title) LIKE LOWER(CONCAT('%', :search, '%'))) " +
           "AND (:subjectId IS NULL OR m.subject.id = :subjectId)")
    Page<StudyMaterial> searchMaterials(@Param("search") String search,
                                        @Param("subjectId") Long subjectId,
                                        Pageable pageable);
}
