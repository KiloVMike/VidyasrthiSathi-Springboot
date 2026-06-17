package com.krishna.vidyarthisathi.service.impl;

import com.krishna.vidyarthisathi.entity.StudyMaterial;
import com.krishna.vidyarthisathi.repository.StudyMaterialRepository;
import com.krishna.vidyarthisathi.service.StudyMaterialService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class StudyMaterialServiceImpl implements StudyMaterialService {

    private final StudyMaterialRepository studyMaterialRepository;

    public StudyMaterialServiceImpl(StudyMaterialRepository studyMaterialRepository) {
        this.studyMaterialRepository = studyMaterialRepository;
    }

    @Override
    public StudyMaterial createMaterial(StudyMaterial material) {
        return studyMaterialRepository.save(material);
    }

    @Override
    public StudyMaterial updateMaterial(Long id, StudyMaterial material) {
        StudyMaterial m = studyMaterialRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Material not found"));
        m.setTitle(material.getTitle());
        m.setSubject(material.getSubject());
        m.setDescription(material.getDescription());
        m.setFilePath(material.getFilePath());
        m.setExternalLink(material.getExternalLink());
        return studyMaterialRepository.save(m);
    }

    @Override
    public void deleteMaterial(Long id) {
        studyMaterialRepository.deleteById(id);
    }

    @Override
    public Optional<StudyMaterial> findById(Long id) {
        return studyMaterialRepository.findById(id);
    }

    @Override
    public Page<StudyMaterial> searchMaterials(String search, Long subjectId, Pageable pageable) {
        return studyMaterialRepository.searchMaterials(search, subjectId, pageable);
    }

    @Override
    public List<StudyMaterial> findBySubjectId(Long subjectId) {
        return studyMaterialRepository.findBySubjectId(subjectId);
    }

    @Override
    public long count() {
        return studyMaterialRepository.count();
    }
}
