package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.model.Developer;

import java.util.List;
import java.util.Optional;

public interface DeveloperService {

    public List<Developer> getAllDevelopers();

    public Optional<Developer> getDeveloperById(Long developerId);

    public List<Developer> getDevelopersBySkill(String skill);

    public Developer createDeveloper(Developer newDeveloper);

}
