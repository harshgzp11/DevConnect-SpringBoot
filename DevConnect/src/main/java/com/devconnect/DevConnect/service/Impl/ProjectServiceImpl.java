package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class ProjectServiceImpl implements ProjectService {

    private static final int MAX_COLUMN_LENGTH = 255;

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public ProjectServiceImpl(
            ProjectRepository projectRepository,
            DeveloperRepository developerRepository,
            SkillRepository skillRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getAllProjects() {
        return mapToResponseDTOList(projectRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long id) {
        Project project = findProjectOrThrow(id);
        return ProjectResponseDTO.from(project);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            return List.of();
        }
        return mapToResponseDTOList(projectRepository.findProjectsBySkill(skill));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer", "id", developerId);
        }
        return mapToResponseDTOList(projectRepository.findProjectsByDeveloperId(developerId));
    }

    @Override
    @Transactional
    public ProjectResponseDTO createProject(CreateProjectRequestDTO createProjectRequestDTO) {
        requireNonBlank(createProjectRequestDTO.getProjectTitle(), "projectTitle");
        validateMaxLength(createProjectRequestDTO.getProjectTitle(), "projectTitle");
        requireNonBlank(createProjectRequestDTO.getDescription(), "description");
        validateMaxLength(createProjectRequestDTO.getDescription(), "description");
        validateMaxLength(createProjectRequestDTO.getGithubUrl(), "githubUrl");
        Developer owner = resolveDeveloperOrBadRequest(createProjectRequestDTO.getOwnerId(), "ownerId");

        List<Skill> techStack = resolveSkillsByIds(createProjectRequestDTO.getTechStackIds());

        Project project = new Project();
        project.setProjectTitle(createProjectRequestDTO.getProjectTitle());
        project.setDescription(createProjectRequestDTO.getDescription());
        project.setOwner(owner);
        project.setGithubUrl(createProjectRequestDTO.getGithubUrl());
        project.setTechStack(techStack);

        Project savedProject = projectRepository.save(project);
        return ProjectResponseDTO.from(savedProject);
    }

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(Long id, UpdateProjectRequestDTO updateProjectRequestDTO) {
        Project existing = findProjectOrThrow(id);
        requireNonBlank(updateProjectRequestDTO.getProjectTitle(), "projectTitle");
        validateMaxLength(updateProjectRequestDTO.getProjectTitle(), "projectTitle");
        requireNonBlank(updateProjectRequestDTO.getDescription(), "description");
        validateMaxLength(updateProjectRequestDTO.getDescription(), "description");
        validateMaxLength(updateProjectRequestDTO.getGithubUrl(), "githubUrl");
        Developer owner = resolveDeveloperOrBadRequest(updateProjectRequestDTO.getOwnerId(), "ownerId");

        List<Skill> techStack = resolveSkillsByIds(updateProjectRequestDTO.getTechStackIds());

        existing.setProjectTitle(updateProjectRequestDTO.getProjectTitle());
        existing.setDescription(updateProjectRequestDTO.getDescription());
        existing.setOwner(owner);
        existing.setGithubUrl(updateProjectRequestDTO.getGithubUrl());
        existing.setTechStack(techStack);

        Project savedProject = projectRepository.save(existing);
        return ProjectResponseDTO.from(savedProject);
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long id, PatchProjectRequestDTO patchProjectRequestDTO) {
        Project existing = findProjectOrThrow(id);

        requireNonBlankIfProvided(
                patchProjectRequestDTO.hasProjectTitle(),
                patchProjectRequestDTO.getProjectTitle(),
                "projectTitle");
        if (patchProjectRequestDTO.hasProjectTitle()) {
            validateMaxLength(patchProjectRequestDTO.getProjectTitle(), "projectTitle");
        }
        requireNonBlankIfProvided(
                patchProjectRequestDTO.hasDescription(),
                patchProjectRequestDTO.getDescription(),
                "description");
        if (patchProjectRequestDTO.hasDescription()) {
            validateMaxLength(patchProjectRequestDTO.getDescription(), "description");
        }
        if (patchProjectRequestDTO.hasGithubUrl()) {
            validateMaxLength(patchProjectRequestDTO.getGithubUrl(), "githubUrl");
        }
        if (patchProjectRequestDTO.hasOwnerId() && patchProjectRequestDTO.getOwnerId() == null) {
            throw new BadRequestException("ownerId must not be null");
        }

        Developer updatedOwner = patchProjectRequestDTO.hasOwnerId()
                ? resolveDeveloperOrBadRequest(patchProjectRequestDTO.getOwnerId(), "ownerId")
                : null;
        List<Skill> resolvedTechStack = patchProjectRequestDTO.hasTechStackIds()
                ? resolveSkillsByIds(patchProjectRequestDTO.getTechStackIds())
                : null;

        if (patchProjectRequestDTO.hasProjectTitle()) {
            existing.setProjectTitle(patchProjectRequestDTO.getProjectTitle());
        }
        if (patchProjectRequestDTO.hasDescription()) {
            existing.setDescription(patchProjectRequestDTO.getDescription());
        }
        if (updatedOwner != null) {
            existing.setOwner(updatedOwner);
        }
        if (patchProjectRequestDTO.hasGithubUrl()) {
            existing.setGithubUrl(patchProjectRequestDTO.getGithubUrl());
        }
        if (patchProjectRequestDTO.hasTechStackIds()) {
            existing.setTechStack(resolvedTechStack);
        }

        Project savedProject = projectRepository.save(existing);
        return ProjectResponseDTO.from(savedProject);
    }

    private Project findProjectOrThrow(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", id));
    }

    private Developer resolveDeveloperOrBadRequest(Long developerId, String fieldName) {
        if (developerId == null) {
            throw new BadRequestException(fieldName + " must not be null");
        }
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new BadRequestException(
                        "Invalid or unknown " + fieldName + ": " + developerId));
    }

    private List<Skill> resolveSkillsByIds(List<Long> skillIds) {
        if (skillIds == null || skillIds.isEmpty()) {
            return new ArrayList<>();
        }
        Set<Long> uniqueIds = new LinkedHashSet<>();
        for (Long skillId : skillIds) {
            if (skillId == null) {
                throw new BadRequestException("techStackIds must not contain null values");
            }
            uniqueIds.add(skillId);
        }

        List<Skill> foundSkills = skillRepository.findAllById(uniqueIds);
        if (foundSkills.size() != uniqueIds.size()) {
            Set<Long> foundIds = new HashSet<>();
            for (Skill skill : foundSkills) {
                foundIds.add(skill.getId());
            }
            List<Long> missingIds = new ArrayList<>();
            for (Long id : uniqueIds) {
                if (!foundIds.contains(id)) {
                    missingIds.add(id);
                }
            }
            throw new BadRequestException("Invalid or unknown skill IDs in techStackIds: " + missingIds);
        }
        return new ArrayList<>(foundSkills);
    }

    private List<ProjectResponseDTO> mapToResponseDTOList(List<Project> projects) {
        return projects.stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    private void requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new BadRequestException(fieldName + " is required and must not be blank");
        }
    }

    private void requireNonBlankIfProvided(boolean provided, String value, String fieldName) {
        if (provided && (value == null || value.isBlank())) {
            throw new BadRequestException(fieldName + " must not be null or blank");
        }
    }

    private void validateMaxLength(String value, String fieldName) {
        if (value != null && value.length() > MAX_COLUMN_LENGTH) {
            throw new BadRequestException(fieldName + " must not exceed " + MAX_COLUMN_LENGTH + " characters");
        }
    }
}
