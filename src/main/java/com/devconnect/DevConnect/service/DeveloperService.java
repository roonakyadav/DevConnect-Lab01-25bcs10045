package com.devconnect.DevConnect.service;
import com.devconnect.DevConnect.dto.developer.*;
import java.util.List;
public interface DeveloperService {
    List<DeveloperResponse> getAllDevelopers();
    DeveloperResponse getDeveloperById(Long id);
    List<DeveloperResponse> getDeveloperBySkill(String skill);
    DeveloperResponse createDeveloper(CreateDeveloperRequest request);
    DeveloperResponse replaceDeveloper(Long id, CreateDeveloperRequest request);
    DeveloperResponse updateDeveloper(Long id, PatchDeveloperRequest request);
}
