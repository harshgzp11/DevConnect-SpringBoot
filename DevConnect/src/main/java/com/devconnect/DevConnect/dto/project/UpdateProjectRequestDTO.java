package com.devconnect.DevConnect.dto.project;

import java.util.List;

/**
 * Full-replacement (PUT) request contract for updating an existing Project.
 * Required fields ({@code projectTitle}, {@code description}, {@code ownerId}) must be provided.
 * Optional fields ({@code githubUrl}, {@code techStackIds}) replace existing values;
 * omitting them or passing {@code null} clears {@code githubUrl} and empties {@code techStack}.
 * Server-controlled {@code id} and {@code createdAt} remain unchanged.
 */
public class UpdateProjectRequestDTO {

    private String projectTitle;

    private String description;

    private Long ownerId;

    private String githubUrl;

    private List<Long> techStackIds;

    public UpdateProjectRequestDTO() {}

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
