package com.krishna.vidyarthisathi.service;

import com.krishna.vidyarthisathi.entity.StudyMaterial;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface StudyMaterialService {
    StudyMaterial createMaterial(StudyMaterial material);
    StudyMaterial updateMaterial(Long id, StudyMaterial material);
    void deleteMaterial(Long id);
    Optional<StudyMaterial> findById(Long id);
    Page<StudyMaterial> searchMaterials(String search, Long subjectId, Pageable pageable);
    List<StudyMaterial> findBySubjectId(Long subjectId);
    long count();
}
