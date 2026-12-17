package com.devconnect.DevConnect.dto.project;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.List;

/**
 * Partial-update (PATCH) request contract for updating an existing Project.
 * <p>
 * Omitted vs explicit null semantics:
 * - Omitted JSON fields ({@code hasX() == false}) leave the stored Project field unchanged.
 * - Explicit {@code null} on optional nullable fields ({@code githubUrl}, {@code techStackIds})
 *   clears the value (sets {@code githubUrl} to {@code null} and clears {@code techStack}
 *   to an empty list).
 * - Explicit {@code null} (or blank text) on required fields ({@code projectTitle},
 *   {@code description}, {@code ownerId}) is rejected with 400 Bad Request.
 * - Server-controlled fields ({@code id}, {@code createdAt}) are never accepted from clients.
 */
public class PatchProjectRequestDTO {

    private String projectTitle;

    private String description;

    private Long ownerId;

    private String githubUrl;

    private List<Long> techStackIds;

    private boolean projectTitleProvided;
    private boolean descriptionProvided;
    private boolean ownerIdProvided;
    private boolean githubUrlProvided;
    private boolean techStackIdsProvided;

    public PatchProjectRequestDTO() {}

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
        this.projectTitleProvided = true;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        this.descriptionProvided = true;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
        this.ownerIdProvided = true;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
        this.githubUrlProvided = true;
    }

    public List<Long> getTechStackIds() {
        return techStackIds;
    }

    public void setTechStackIds(List<Long> techStackIds) {
        this.techStackIds = techStackIds;
        this.techStackIdsProvided = true;
    }

    @JsonIgnore
    public boolean hasProjectTitle() {
        return projectTitleProvided;
    }

    @JsonIgnore
    public boolean hasDescription() {
        return descriptionProvided;
    }

    @JsonIgnore
    public boolean hasOwnerId() {
        return ownerIdProvided;
    }

    @JsonIgnore
    public boolean hasGithubUrl() {
        return githubUrlProvided;
    }

    @JsonIgnore
    public boolean hasTechStackIds() {
        return techStackIdsProvided;
    }
}
