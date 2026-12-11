package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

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
    public Optional<Developer> getDeveloperById(Long developerId) {
        return developerRepository.findById(developerId);
    }

    @Override
    public List<Developer> getDevelopersBySkill(String skill) {
        return developerRepository.getDeveloperBySkill(skill);
    }

    @Override
    public DeveloperResponse createDeveloper(CreateDeveloperRequestDTO request) {

        if (developerRepository.existsByEmailOrPhoneNumber(request.getEmail(),
                request.getPhoneNumber())) {
            return null;
        }

        Developer newDeveloper = new Developer();
        newDeveloper.setName(request.getName());
        newDeveloper.setEmail(request.getEmail());
        newDeveloper.setPhoneNumber(request.getPhoneNumber());
        newDeveloper.setBio(request.getBio());
        newDeveloper.setGitHubURL(request.getGithubUrl());
        newDeveloper.setLinkedInURL(request.getLinkedInUrl());

        newDeveloper.addSkill(findOrCreateSkill("React", "Frontend"));
        newDeveloper.addSkill(findOrCreateSkill("Java", "Backend"));
        newDeveloper.addSkill(findOrCreateSkill("JavaScript", "Language"));
        newDeveloper.addSkill(findOrCreateSkill("Python", "Language"));
        newDeveloper.addSkill(findOrCreateSkill("Numpy", "Data"));

        Developer saved = developerRepository.save(newDeveloper);

        DeveloperResponse response = new DeveloperResponse();
        response.setDeveloperId(saved.getDeveloperId());
        response.setName(saved.getName());
        response.setEmail(saved.getEmail());
        response.setPhoneNumber(saved.getPhoneNumber());
        response.setBio(saved.getBio());
        response.setSkills(saved.getSkills());
        response.setLinkedInURL(saved.getLinkedInURL());
        response.setGitHubURL(saved.getGitHubURL());
        response.setCreatedAt(saved.getCreatedAt());
        response.setUpdatedAt(saved.getUpdatedAt());
        return response;
    }

    private Skill findOrCreateSkill(String name, String category) {
        return skillRepository.findByNameIgnoreCase(name)
                .orElseGet(() -> skillRepository.save(new Skill(name, category)));
    }

}
