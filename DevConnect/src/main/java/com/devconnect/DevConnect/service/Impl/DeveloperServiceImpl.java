package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository,
                                SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    public List<Developer> getAllDevelopers() {
        return developerRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponseDTO getDeveloperById(Long developerId) {
        Developer developer = developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Developer", "id", developerId
                ));

        return DeveloperResponseDTO.from(developer);
    }

    @Override
    public List<Developer> getDevelopersBySkill(String skill) {
        return developerRepository.getDeveloperBySkill(skill);
    }

    @Override
    public DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO request) {

        if (developerRepository.existsByEmailOrPhoneNumber(request.getEmail(),
                request.getPhoneNumber())) {
            return null;
        }

        Developer newDev = new Developer();
        newDev.setName(request.getName());
        newDev.setEmail(request.getEmail());
        newDev.setPhoneNumber(request.getPhoneNumber());
        newDev.setBio(request.getBio());
        newDev.setGitHubURL(request.getGithubUrl());
        newDev.setLinkedInURL(request.getLinkedInUrl());
        newDev.setYearsOfExperience(request.getYearsOfExperience());

        newDev.addSkill(findOrCreateSkill("React", "Frontend"));
        newDev.addSkill(findOrCreateSkill("Java", "Backend"));
        newDev.addSkill(findOrCreateSkill("JavaScript", "Language"));
        newDev.addSkill(findOrCreateSkill("Python", "Language"));
        newDev.addSkill(findOrCreateSkill("Numpy", "Data"));

        Developer saved = developerRepository.save(newDev);
        return DeveloperResponseDTO.from(saved);
    }

    private Skill findOrCreateSkill(String name, String category) {
        return skillRepository.findByNameIgnoreCase(name)
                .orElseGet(() -> skillRepository.save(new Skill(name, category)));
    }

}
