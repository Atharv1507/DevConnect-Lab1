package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;


import java.util.List;

public interface ProjectService {

    public List<ProjectResponse> getAllProjects();

    public ProjectResponse getProjectById(Long projectId);

    public List<ProjectResponse> getProjectBySkill(String skill);

    public List<ProjectResponse> getProjectByDeveloperId(Long developerId);

    public ProjectResponse createProject(CreateProjectRequest project);

    public ProjectResponse replaceProject(Long projectId, CreateProjectRequest project);

    public ProjectResponse updateProject(Long projectId,PatchProjectRequest updatedValues);
}
