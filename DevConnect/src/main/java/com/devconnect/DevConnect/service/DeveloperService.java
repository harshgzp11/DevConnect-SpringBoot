package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.model.Developer;

import java.util.List;

public interface DeveloperService {

    public List<Developer> getAllDevelopers();

    public DeveloperResponseDTO getDeveloperById(Long developerId);

    public List<Developer> getDevelopersBySkill(String skill);

    public DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO createDeveloperRequestDTO);

}
