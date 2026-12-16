package com.devconnect.DevConnect.service;
import com.devconnect.DevConnect.dto.project.*;
import java.util.List;
public interface ProjectService {
    List<ProjectResponse> getAllProjects();
    ProjectResponse getProjectById(Long id);
    List<ProjectResponse> getProjectBySkill(String skill);
    ProjectResponse createProject(CreateProjectRequest request);
    ProjectResponse replaceProject(Long id, CreateProjectRequest request);
    ProjectResponse updateProject(Long id, PatchProjectRequest request);
    List<ProjectResponse> getProjectByDeveloperId(Long id);
}
