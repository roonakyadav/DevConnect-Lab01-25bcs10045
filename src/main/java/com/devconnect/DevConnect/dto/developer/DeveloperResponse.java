package com.devconnect.DevConnect.dto.developer;

import java.util.List;
import java.time.LocalDateTime;

public record DeveloperResponse(Long id, String name, String email, String phoneNumber, String bio, String city, String githubUrl, String linkedInUrl, Double yearsOfExperience, List<Long> skillIds, LocalDateTime createdAt, LocalDateTime updatedAt) {}
