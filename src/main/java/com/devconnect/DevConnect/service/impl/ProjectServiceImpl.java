package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.project.*;
import com.devconnect.DevConnect.model.*;
import com.devconnect.DevConnect.repository.*;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import static com.devconnect.DevConnect.service.impl.ServiceSupport.*;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {
    private final ProjectRepository projects;
    private final DeveloperRepository developers;
    private final SkillRepository skills;

    public ProjectServiceImpl(ProjectRepository projects, DeveloperRepository developers, SkillRepository skills) {
        this.projects = projects; this.developers = developers; this.skills = skills;
    }
    private Project find(Long id) { return projects.findById(id).orElseThrow(() -> missing("Project " + id)); }
    private Developer developer(Long id) { return developers.findById(id).orElseThrow(() -> missing("Developer " + id)); }
    private List<Long> memberIds(Project p) { return p.getMembers().stream().map(m -> m.getDeveloper().getId()).sorted().toList(); }
    private ProjectResponse response(Project p) {
        return new ProjectResponse(p.getProjectId(), p.getProjectTitle(), p.getProjectDescription(),
            p.getGitHubUrl(), p.getProjectOwner().getId(), List.copyOf(p.getSkills()), skillIds(p.getTechStack()),
            memberIds(p), p.getProjectCreatedAt());
    }

    @Transactional(readOnly = true)
    public List<ProjectResponse> getAllProjects() { return projects.findAll().stream().map(this::response).toList(); }
    @Transactional(readOnly = true)
    public ProjectResponse getProjectById(Long id) { return response(find(id)); }
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectBySkill(String skill) { return projects.getProjectBySkill(skill).stream().map(this::response).toList(); }
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectByDeveloperId(Long id) {
        developer(id);
        return projects.getProjectByDeveloperId(id).stream().map(this::response).toList();
    }
    public ProjectResponse createProject(CreateProjectRequest r) { return save(new Project(), r); }
    public ProjectResponse replaceProject(Long id, CreateProjectRequest r) { return save(find(id), r); }
    public ProjectResponse updateProject(Long id, PatchProjectRequest r) {
        Project p = find(id);
        return save(p, new CreateProjectRequest(or(r.projectTitle(), p.getProjectTitle()),
            or(r.projectDescription(), p.getProjectDescription()), or(r.gitHubUrl(), p.getGitHubUrl()),
            or(r.projectOwnerId(), p.getProjectOwner().getId()), or(r.skills(), p.getSkills()),
            or(r.techStackIds(), skillIds(p.getTechStack())), or(r.memberIds(), memberIds(p))));
    }

    private ProjectResponse save(Project p, CreateProjectRequest r) {
        required(r.projectTitle(), "projectTitle", 255);
        required(r.projectDescription(), "projectDescription", 255);
        if (r.projectOwnerId() == null || r.projectOwnerId() <= 0) throw invalid("projectOwnerId is required");
        Developer owner = developer(r.projectOwnerId());
        List<Skill> tech = skills(skills, r.techStackIds());
        List<Developer> members = ids(r.memberIds()).stream().map(this::developer).toList();
        List<String> names = r.skills() == null ? List.of() : r.skills();
        for (String name : names) required(name, "skill", 255);
        p.setProjectTitle(r.projectTitle()); p.setProjectDescription(r.projectDescription());
        p.setGitHubUrl(optional(r.gitHubUrl(), "gitHubUrl", 255));
        p.setProjectOwner(owner);
        p.setSkills(new ArrayList<>(new LinkedHashSet<>(names)));
        p.setTechStack(new ArrayList<>(tech));

        // Keep existing membership roles and join timestamps, remove only omitted members.
        List<Long> wanted = members.stream().map(Developer::getId).toList();
        p.getMembers().removeIf(m -> !wanted.contains(m.getDeveloper().getId()));
        for (Developer d : members) {
            if (p.getMembers().stream().noneMatch(m -> m.getDeveloper().getId().equals(d.getId()))) {
                ProjectMember m = new ProjectMember();
                m.setDeveloper(d); m.setProject(p); m.setRole(ProjectMemberRole.MEMBER);
                p.getMembers().add(m);
            }
        }
        return response(projects.saveAndFlush(p));
    }
}
