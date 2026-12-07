package com.ctu.ictlearninghub.auth.service.authservice;

import com.ctu.ictlearninghub.auth.dto.m2dto.MaterialRequest;
import com.ctu.ictlearninghub.auth.dto.m2dto.MaterialResponse;
import com.ctu.ictlearninghub.auth.entity.authentity.User;
import org.springframework.core.io.Resource;

import java.util.List;

public interface LearningMaterialService {
    List<MaterialResponse> getMaterialsBySubject(Long subjectId, User currentUser);
    MaterialResponse getMaterialById(Long id, User currentUser);
    MaterialResponse createMaterial(MaterialRequest request);
    MaterialResponse submitMaterial(MaterialRequest request, User teacher);
    List<MaterialResponse> getPendingMaterials();
    List<MaterialResponse> getSubmittedMaterials(User teacher);
    MaterialResponse approveMaterial(Long id);
    void rejectPendingMaterial(Long id);
    MaterialResponse updateMaterial(Long id, MaterialRequest request);
    void deleteMaterial(Long id);
    Resource getDownloadableFile(Long id, User currentUser);
}
