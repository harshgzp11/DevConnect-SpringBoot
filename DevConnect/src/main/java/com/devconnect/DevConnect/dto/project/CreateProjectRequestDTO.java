package com.devconnect.DevConnect.dto.project;

import java.util.List;

/**
 * Request contract for creating a new Project.
 * Required fields: {@code projectTitle}, {@code description}, {@code ownerId}.
 * Optional fields: {@code githubUrl}, {@code techStackIds} (Skill IDs).
 * Server-controlled fields ({@code id}, {@code createdAt}) are never accepted from clients.
 */
public class CreateProjectRequestDTO {

    private String projectTitle;

    private String description;

    private Long ownerId;

    private String githubUrl;

    private List<Long> techStackIds;

    public CreateProjectRequestDTO() {}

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

    public List<Long> getTechStackIds() {
        return techStackIds;
    }

    public void setTechStackIds(List<Long> techStackIds) {
        this.techStackIds = techStackIds;
    }
}
