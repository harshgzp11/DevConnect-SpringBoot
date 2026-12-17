package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;

import java.util.List;

public interface ProjectService {

    public List<ProjectResponseDTO> getAllProjects();

    public ProjectResponseDTO getProjectById(Long id);

    public List<ProjectResponseDTO> getProjectsBySkill(String skill);

    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long id);

    public ProjectResponseDTO createProject(CreateProjectRequestDTO createProjectRequestDTO);

    public ProjectResponseDTO replaceProject(Long id, UpdateProjectRequestDTO updateProjectRequestDTO);

    public ProjectResponseDTO updateProject(Long id, PatchProjectRequestDTO patchProjectRequestDTO);

}
