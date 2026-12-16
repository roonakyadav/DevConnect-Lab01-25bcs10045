package com.devconnect.DevConnect.dto.project;

import java.util.List;
import java.time.LocalDateTime;

public record CreateProjectRequest(String projectTitle, String projectDescription, String gitHubUrl, Long projectOwnerId, List<String> skills, List<Long> techStackIds, List<Long> memberIds) {}
