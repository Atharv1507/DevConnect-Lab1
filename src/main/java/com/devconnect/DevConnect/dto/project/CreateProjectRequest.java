package com.devconnect.DevConnect.dto.project;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CreateProjectRequest {

    @NotBlank(message = "Project title is required and must not be blank")
    @Size(max = 255, message = "Project title must not exceed 255 characters")
    private String projectTitle;

    @NotBlank(message = "Project description is required and must not be blank")
    @Size(max = 255, message = "Project description must not exceed 255 characters")
    private String projectDescription;

    @NotNull(message = "Owner ID is required")
    private Long ownerId;

    @Size(max = 255, message = "Github URL must not exceed 255 characters")
    private String githubUrl;

    private List<Long> skillIds;

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
    }

    public String getProjectDescription() {
        return projectDescription;
    }

    public void setProjectDescription(String projectDescription) {
        this.projectDescription = projectDescription;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public List<Long> getSkillIds() {
        return skillIds;
    }

    public void setSkillIds(List<Long> skillIds) {
        this.skillIds = skillIds;
    }
}
