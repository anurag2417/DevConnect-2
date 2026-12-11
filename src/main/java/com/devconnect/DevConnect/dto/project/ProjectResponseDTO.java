package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.Project;

import java.time.LocalDateTime;
import java.util.List;

public class ProjectResponseDTO {

    private Long id;
    private String projectTitle;
    private String description;
    private Long ownerId;
    private String ownerName;
    private String githubUrl;
    private List<String> techStack;
    private LocalDateTime createdAt;

    public static ProjectResponseDTO from(Project project) {
        ProjectResponseDTO response = new ProjectResponseDTO();
        response.id = project.getProjectId();
        response.projectTitle = project.getProjectTitle();
        response.description = project.getDescription();
        response.ownerId = project.getOwner().getDeveloperId();
        response.ownerName = project.getOwner().getName();
        response.githubUrl = project.getGithubUrl();
        response.techStack = project.getTechStack() == null
                ? List.of()
                : project.getTechStack().stream().map(skill -> skill.getName()).sorted().toList();
        response.createdAt = project.getCreatedAt();
        return response;
    }

    public Long getId() {
        return id;
    }

    public String getProjectTitle() {
        return projectTitle;
    }

    public String getDescription() {
        return description;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public List<String> getTechStack() {
        return techStack;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
