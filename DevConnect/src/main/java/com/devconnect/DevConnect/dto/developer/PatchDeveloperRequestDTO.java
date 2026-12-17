package com.devconnect.DevConnect.dto.developer;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.URL;

import java.util.List;

/**
 * Partial-update (PATCH) request contract for updating an existing Developer.
 * <p>
 * Omitted vs explicit null semantics:
 * - Omitted JSON fields (hasX() == false) leave the stored Developer field unchanged.
 * - Explicit null on optional nullable fields (githubUrl, linkedInUrl, skillIds) clears
 *   the value (sets URLs to null and clears skills to an empty list).
 * - Explicit null (or blank text) on required fields (name, email, phoneNumber, bio,
 *   yearsOfExperience) is rejected with 400 Bad Request.
 * - Server-controlled fields (id, createdAt, updatedAt) are not accepted from clients.
 */
public class PatchDeveloperRequestDTO {

    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;

    @Email(message = "Email must be a valid email address.")
    @Size(max = 255, message = "Email must not exceed 255 characters")
    private String email;

    @Size(min = 8, max = 16, message = "Phone number must be between 8 and 16 length")
    @Pattern(
            regexp = "^\\+[1-9]\\d{6,14}$",
            message = "Phone number must be in valid E.164 international format (e.g., +919876543210)"
    )
    private String phoneNumber;

    @Size(max = 2000, message = "Bio must not exceed 2000 characters")
    private String bio;

    @URL(message = "Please enter a valid URL")
    @Size(max = 255, message = "GitHub URL must not exceed 255 characters")
    private String githubUrl;

    @URL(message = "Please enter a valid URL")
    @Size(max = 255, message = "LinkedIn URL must not exceed 255 characters")
    private String linkedInUrl;

    @Min(value = 0, message = "Years of experience cannot be negative")
    @Max(value = 60, message = "Years of experience cannot exceed 60")
    private Double yearsOfExperience;

    private List<Long> skillIds;

    private boolean nameProvided;
    private boolean emailProvided;
    private boolean phoneNumberProvided;
    private boolean bioProvided;
    private boolean githubUrlProvided;
    private boolean linkedInUrlProvided;
    private boolean yearsOfExperienceProvided;
    private boolean skillIdsProvided;

    public PatchDeveloperRequestDTO() {}

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        this.nameProvided = true;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
        this.emailProvided = true;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
        this.phoneNumberProvided = true;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
        this.bioProvided = true;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
        this.githubUrlProvided = true;
    }

    public String getLinkedInUrl() {
        return linkedInUrl;
    }

    public void setLinkedInUrl(String linkedInUrl) {
        this.linkedInUrl = linkedInUrl;
        this.linkedInUrlProvided = true;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
        this.yearsOfExperienceProvided = true;
    }

    public List<Long> getSkillIds() {
        return skillIds;
    }

    public void setSkillIds(List<Long> skillIds) {
        this.skillIds = skillIds;
        this.skillIdsProvided = true;
    }

    @JsonIgnore
    public boolean hasName() {
        return nameProvided;
    }

    @JsonIgnore
    public boolean hasEmail() {
        return emailProvided;
    }

    @JsonIgnore
    public boolean hasPhoneNumber() {
        return phoneNumberProvided;
    }

    @JsonIgnore
    public boolean hasBio() {
        return bioProvided;
    }

    @JsonIgnore
    public boolean hasGithubUrl() {
        return githubUrlProvided;
    }

    @JsonIgnore
    public boolean hasLinkedInUrl() {
        return linkedInUrlProvided;
    }

    @JsonIgnore
    public boolean hasYearsOfExperience() {
        return yearsOfExperienceProvided;
    }

    @JsonIgnore
    public boolean hasSkillIds() {
        return skillIdsProvided;
    }
}
