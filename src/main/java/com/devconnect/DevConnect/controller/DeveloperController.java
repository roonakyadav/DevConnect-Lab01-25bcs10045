package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.developer.*;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/developers")
public class DeveloperController {
    private final DeveloperService service;
    public DeveloperController(DeveloperService service) { this.service = service; }

    @GetMapping
    public List<DeveloperResponse> getAll() { return service.getAllDevelopers(); }

    @GetMapping("/{id}")
    public DeveloperResponse getById(@PathVariable Long id) { return service.getDeveloperById(id); }

    @GetMapping("/search")
    public List<DeveloperResponse> search(@RequestParam String skill) { return service.getDeveloperBySkill(skill); }

    @PostMapping
    public ResponseEntity<DeveloperResponse> create(@RequestBody CreateDeveloperRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createDeveloper(request));
    }

    @PutMapping("/{id}")
    public DeveloperResponse replace(@PathVariable Long id, @RequestBody CreateDeveloperRequest request) {
        return service.replaceDeveloper(id, request);
    }

    @PatchMapping("/{id}")
    public DeveloperResponse update(@PathVariable Long id, @RequestBody PatchDeveloperRequest request) {
        return service.updateDeveloper(id, request);
    }
}
