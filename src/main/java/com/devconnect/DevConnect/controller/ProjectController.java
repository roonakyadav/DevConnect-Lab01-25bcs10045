package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.project.*;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {
    private final ProjectService service;
    public ProjectController(ProjectService service) { this.service = service; }

    @GetMapping
    public List<ProjectResponse> getAll() { return service.getAllProjects(); }

    @GetMapping("/{id}")
    public ProjectResponse getById(@PathVariable Long id) { return service.getProjectById(id); }

    @GetMapping("/search")
    public List<ProjectResponse> search(@RequestParam String skill) { return service.getProjectBySkill(skill); }

    @PostMapping
    public ResponseEntity<ProjectResponse> create(@RequestBody CreateProjectRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createProject(request));
    }

    @PutMapping("/{id}")
    public ProjectResponse replace(@PathVariable Long id, @RequestBody CreateProjectRequest request) {
        return service.replaceProject(id, request);
    }

    @PatchMapping("/{id}")
    public ProjectResponse update(@PathVariable Long id, @RequestBody PatchProjectRequest request) {
        return service.updateProject(id, request);
    }

    @GetMapping("/developer/{developerId}")
    public List<ProjectResponse> byDeveloper(@PathVariable Long developerId) {
        return service.getProjectByDeveloperId(developerId);
    }
}
