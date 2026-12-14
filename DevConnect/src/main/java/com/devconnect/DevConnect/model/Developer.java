package com.devconnect.DevConnect.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

@Entity
@Table(name = "developers")
//@IdClass(DeveloperPrimaryKey.class)
public class Developer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "developer_id")
    private Long developerId;

    // @EmbeddedId
    // private DeveloperPrimaryKey developerPrimaryKey;

    @Column(name = "developer_name", nullable = false)
    private String name;

    @Column(name = "developer_email", nullable = false, unique = true)
    private String email;

    @Column(name = "developer_phone_number", nullable = false, unique = true)
    private String phoneNumber;

    @Column(name = "bio", nullable = false)
    private String bio;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "developer_skills",
        joinColumns = @JoinColumn(name = "developer_id", referencedColumnName = "developer_id"),
        inverseJoinColumns = @JoinColumn(name = "skill_id", referencedColumnName = "skill_id"),
        foreignKey = @ForeignKey(name = "developer_skills_developer_fk"),
        inverseForeignKey = @ForeignKey(name = "developer_skills_skill_fk")
    )
    private List<Skill> skills = new ArrayList<>();

    @Column(name = "linkedin_url")
    private String linkedInURL;

    @Column(name = "github_url")
    private String gitHubURL;

    @Column(name = "years_of_experience")
    private Double yearsOfExperience;

    @Column(name = "created_at", 
            nullable = false,
            updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at",
            nullable = false)
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "developer", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<ProjectMember> projectsEnrolled = new ArrayList<>();

    @OneToMany(mappedBy = "owner", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Project> projectsOwned = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Developer() {} // No arg constructor --> Required by Spring JPA

    public Developer(String name, String email, String phoneNumber) {
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
        this.skills = new ArrayList<>();
    }

    public Long getDeveloperId() {
        return developerId;
    }

    public void setDeveloperId(Long developerId) {
        this.developerId = developerId;
    }

    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
    public String getBio() {
        return bio;
    }
    public void setBio(String bio) {
        this.bio = bio;
    }
    public List<Skill> getSkills() {
        return skills;
    }

    public void setSkills(List<Skill> skills) {
        this.skills = skills;
    }

    public void addSkills(List<Skill> skills) {
        if (skills == null) {
            return;
        }
        if (this.skills == null) {
            this.skills = new ArrayList<>();
        }
        for (Skill skill : skills) {
            addSkill(skill);
        }
    }

    public void addSkill(Skill skill) {
        if (skill == null) {
            return;
        }
        if (this.skills == null) {
            this.skills = new ArrayList<>();
        }
        if (!this.skills.contains(skill)) {
            this.skills.add(skill);
        }
    }

    public String getLinkedInURL() {
        return linkedInURL;
    }

    public void setLinkedInURL(String linkedInURL) {
        this.linkedInURL = linkedInURL;
    }

    public String getGitHubURL() {
        return gitHubURL;
    }

    public void setGitHubURL(String gitHubURL) {
        this.gitHubURL = gitHubURL;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public List<ProjectMember> getProjectsEnrolled() {
        return projectsEnrolled;
    }

    public void setProjectsEnrolled(List<ProjectMember> projectsEnrolled) {
        this.projectsEnrolled = projectsEnrolled;
    }

    public List<Project> getProjectsOwned() {
        return projectsOwned;
    }

    public void setProjectsOwned(List<Project> projectsOwned) {
        this.projectsOwned = projectsOwned;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }

    public int getActiveProjectCount() {
        return projectsOwned == null ? 0 : projectsOwned.size();
    }
}
