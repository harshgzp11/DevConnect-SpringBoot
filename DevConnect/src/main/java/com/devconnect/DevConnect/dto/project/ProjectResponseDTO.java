package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.Project;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Response contract for Project endpoints.
 * Represents related records using {@code ownerId} and {@code techStack} skill names
 * to prevent exposing persistence entities or cyclic entity serialization.
 */
public class ProjectResponseDTO {

    private Long id;
    private String projectTitle;
    private String description;
    private String githubUrl;
    private List<String> techStack;
    private Long ownerId;
    private LocalDateTime createdAt;

    public ProjectResponseDTO() {}

    public static ProjectResponseDTO from(Project project) {
        ProjectResponseDTO dto = new ProjectResponseDTO();
        dto.id = project.getProjectId();
        dto.projectTitle = project.getProjectTitle();
        dto.description = project.getDescription();
        dto.githubUrl = project.getGithubUrl();

        if (project.getTechStack() != null) {
            dto.techStack = project.getTechStack().stream()
                    .map(skill -> skill.getName())
                    .sorted()
                    .collect(Collectors.toList());
        } else {
            dto.techStack = List.of();
        }

        dto.ownerId = project.getOwner() != null ? project.getOwner().getDeveloperId() : null;
        dto.createdAt = project.getCreatedAt();
        return dto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public List<String> getTechStack() {
        return techStack;
    }

    public void setTechStack(List<String> techStack) {
        this.techStack = techStack;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
