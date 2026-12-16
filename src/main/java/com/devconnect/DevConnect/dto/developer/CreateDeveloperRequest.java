package com.devconnect.DevConnect.dto.developer;

import java.util.List;
import java.time.LocalDateTime;

public record CreateDeveloperRequest(String name, String email, String phoneNumber, String bio, String city, String githubUrl, String linkedInUrl, Double yearsOfExperience, List<Long> skillIds) {}
