package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository,
                              SkillRepository skillRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getAllProjects() {
        return toResponseList(projectRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponse getProjectById(Long projectId) {
        return toResponse(findProject(projectId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectBySkill(String skill) {
        return toResponseList(projectRepository.getProjectBySkill(skill));
    }

    // Projects OWNED by the developer. Unknown developer = 404, no projects = empty list
    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectByDeveloperId(Long developerId) {
        findOwner(developerId);
        return toResponseList(projectRepository.findByProjectOwnerId(developerId));
    }

    @Override
    @Transactional
    public ProjectResponse createProject(CreateProjectRequest request) {
        Project project = new Project();
        copyAllFields(request, project);
        return toResponse(projectRepository.save(project));
    }

    // PUT: every field is replaced, so a missing optional field becomes null (skills become empty)
    @Override
    @Transactional
    public ProjectResponse replaceProject(Long projectId, CreateProjectRequest request) {
        Project project = findProject(projectId);
        copyAllFields(request, project);
        return toResponse(projectRepository.save(project));
    }

    // PATCH: a missing or null field is left unchanged; an empty skillIds list clears the skills
    @Override
    @Transactional
    public ProjectResponse updateProject(Long projectId, PatchProjectRequest request) {
        Project project = findProject(projectId);

        if (request.getOwnerId() != null) project.setProjectOwner(findOwner(request.getOwnerId()));
        if (request.getSkillIds() != null) project.setTechStack(findSkills(request.getSkillIds()));
        if (request.getProjectTitle() != null) project.setProjectTitle(request.getProjectTitle());
        if (request.getProjectDescription() != null) project.setProjectDescription(request.getProjectDescription());
        if (request.getGithubUrl() != null) project.setGitHubUrl(request.getGithubUrl());

        return toResponse(projectRepository.save(project));
    }

    // ─── Helpers ─────────────────────────────────────────────────

    private Project findProject(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found"));
    }

    private Developer findOwner(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found"));
    }

    // findAllById silently skips unknown IDs, so compare the counts and return 404 if any is missing
    private List<Skill> findSkills(List<Long> skillIds) {
        if (skillIds == null) return new ArrayList<>();

        Set<Long> uniqueIds = new HashSet<>(skillIds);
        List<Skill> skills = skillRepository.findAllById(uniqueIds);
        if (skills.size() != uniqueIds.size()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "One or more skills not found");
        }
        return skills;
    }

    // Request DTO -> entity, used by create and PUT
    private void copyAllFields(CreateProjectRequest request, Project project) {
        project.setProjectOwner(findOwner(request.getOwnerId()));
        project.setTechStack(findSkills(request.getSkillIds()));
        project.setProjectTitle(request.getProjectTitle());
        project.setProjectDescription(request.getProjectDescription());
        project.setGitHubUrl(request.getGithubUrl());
    }

    // Entity -> response DTO
    private ProjectResponse toResponse(Project project) {
        ProjectResponse response = new ProjectResponse();
        response.setProjectId(project.getProjectId());
        response.setProjectTitle(project.getProjectTitle());
        response.setProjectDescription(project.getProjectDescription());
        response.setOwnerId(project.getProjectOwner().getId());
        response.setGithubUrl(project.getGitHubUrl());
        response.setSkillIds(project.getTechStack().stream().map(Skill::getId).toList());
        return response;
    }

    private List<ProjectResponse> toResponseList(List<Project> projects) {
        List<ProjectResponse> responses = new ArrayList<>();
        for (Project project : projects) {
            responses.add(toResponse(project));
        }
        return responses;
    }
}
