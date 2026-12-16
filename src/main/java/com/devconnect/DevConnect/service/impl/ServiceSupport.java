package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;

final class ServiceSupport {
    private ServiceSupport() {}
    static ResponseStatusException missing(String what) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, what + " not found");
    }
    static ResponseStatusException invalid(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
    static String required(String value, String field, int max) {
        if (value == null || value.isBlank() || value.length() > max) throw invalid(field + " is required (max " + max + " characters)");
        return value;
    }
    static String optional(String value, String field, int max) {
        if (value != null && value.length() > max) throw invalid(field + " is too long");
        return value;
    }
    static List<Long> ids(List<Long> values) {
        if (values == null) return List.of();
        if (values.stream().anyMatch(id -> id == null || id <= 0)) throw invalid("IDs must be positive");
        return new ArrayList<>(new LinkedHashSet<>(values));
    }
    static List<Skill> skills(SkillRepository repository, List<Long> values) {
        return ids(values).stream().map(id -> repository.findById(id).orElseThrow(() -> missing("Skill " + id))).toList();
    }
    static List<Long> skillIds(List<Skill> values) {
        return values.stream().map(Skill::getId).sorted().toList();
    }
    static <T> T or(T value, T old) { return value == null ? old : value; }
}
