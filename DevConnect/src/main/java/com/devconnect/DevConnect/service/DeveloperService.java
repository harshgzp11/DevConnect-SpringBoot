package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.PageResponseDTO;
import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;

import java.util.List;

public interface DeveloperService {

    /*

     */
    public PageResponseDTO<DeveloperResponseDTO> getAllDevelopers(
            int page,
            int size,
            String sortBy,
            String order
    );

    public DeveloperResponseDTO getDeveloperById(Long developerId);

    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill);

    public DeveloperResponseDTO createDeveloper(
            CreateDeveloperRequestDTO createDeveloperRequestDTO);

    public DeveloperResponseDTO replaceDeveloper(
            Long developerId,
            UpdateDeveloperRequestDTO updateDeveloperRequestDTO);

    public DeveloperResponseDTO updateDeveloper(
            Long developerId,
            PatchDeveloperRequestDTO patchDeveloperRequestDTO);

}
