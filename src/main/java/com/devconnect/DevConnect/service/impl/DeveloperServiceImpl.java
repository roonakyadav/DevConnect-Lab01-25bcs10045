package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.developer.*;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.*;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
import static com.devconnect.DevConnect.service.impl.ServiceSupport.*;

@Service
@Transactional
public class DeveloperServiceImpl implements DeveloperService {
    private final DeveloperRepository developers;
    private final SkillRepository skills;

    public DeveloperServiceImpl(DeveloperRepository developers, SkillRepository skills) {
        this.developers = developers;
        this.skills = skills;
    }

    private Developer find(Long id) { return developers.findById(id).orElseThrow(() -> missing("Developer " + id)); }
    private DeveloperResponse response(Developer d) {
        return new DeveloperResponse(d.getId(), d.getName(), d.getEmail(), d.getPhoneNumber(), d.getBio(),
            d.getCity(), d.getGithubInURL(), d.getLinkedInURL(), d.getYearsOfExperience(),
            skillIds(d.getSkills()), d.getCreatedAt(), d.getUpdatedAt());
    }

    @Transactional(readOnly = true)
    public List<DeveloperResponse> getAllDevelopers() { return developers.findAll().stream().map(this::response).toList(); }
    @Transactional(readOnly = true)
    public DeveloperResponse getDeveloperById(Long id) { return response(find(id)); }
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getDeveloperBySkill(String skill) {
        return developers.getDeveloperBySkill(skill).stream().map(this::response).toList();
    }

    public DeveloperResponse createDeveloper(CreateDeveloperRequest r) { return save(new Developer(), r); }
    public DeveloperResponse replaceDeveloper(Long id, CreateDeveloperRequest r) { return save(find(id), r); }
    public DeveloperResponse updateDeveloper(Long id, PatchDeveloperRequest r) {
        Developer d = find(id);
        return save(d, new CreateDeveloperRequest(or(r.name(), d.getName()), or(r.email(), d.getEmail()),
            or(r.phoneNumber(), d.getPhoneNumber()), or(r.bio(), d.getBio()), or(r.city(), d.getCity()),
            or(r.githubUrl(), d.getGithubInURL()), or(r.linkedInUrl(), d.getLinkedInURL()),
            or(r.yearsOfExperience(), d.getYearsOfExperience()), or(r.skillIds(), skillIds(d.getSkills()))));
    }

    private DeveloperResponse save(Developer d, CreateDeveloperRequest r) {
        required(r.name(), "name", 100);
        required(r.email(), "email", 255);
        required(r.phoneNumber(), "phoneNumber", 255);
        required(r.bio(), "bio", 1000);
        if (r.yearsOfExperience() != null && (!Double.isFinite(r.yearsOfExperience()) || r.yearsOfExperience() < 0))
            throw invalid("yearsOfExperience must be nonnegative");
        if (developers.findByEmail(r.email()).filter(other -> !Objects.equals(other.getId(), d.getId())).isPresent()
                || developers.findByPhoneNumber(r.phoneNumber()).filter(other -> !Objects.equals(other.getId(), d.getId())).isPresent())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email or phone number already exists");
        var resolvedSkills = skills(skills, r.skillIds());
        d.setName(r.name()); d.setEmail(r.email()); d.setPhoneNumber(r.phoneNumber()); d.setBio(r.bio());
        d.setCity(optional(r.city(), "city", 255));
        d.setGithubInURL(optional(r.githubUrl(), "githubUrl", 255));
        d.setLinkedInURL(optional(r.linkedInUrl(), "linkedInUrl", 255));
        d.setYearsOfExperience(r.yearsOfExperience());
        d.setSkills(resolvedSkills);
        try { return response(developers.saveAndFlush(d)); }
        catch (DataIntegrityViolationException e) { throw new ResponseStatusException(HttpStatus.CONFLICT, "Developer conflicts with stored data", e); }
    }
}
