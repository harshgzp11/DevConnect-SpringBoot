package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.PageResponseDTO;
import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(
            DeveloperRepository developerRepository,
            SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<DeveloperResponseDTO> getAllDevelopers(
            int page,
            int size,
            String sortBy,
            String order
    ) {
        if (sortBy == null || sortBy.isBlank()) {
            throw new BadRequestException("sortBy must not be blank");
        }
        String resolvedSortBy = "id".equals(sortBy) ? "developerId" : sortBy;

        Sort sort = "ASC".equalsIgnoreCase(order)
                ? Sort.by(resolvedSortBy).ascending()
                : Sort.by(resolvedSortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Developer> developerPage = developerRepository.findAll(pageable);
        Page<DeveloperResponseDTO> responsePage = developerPage.map(DeveloperResponseDTO::from);

        return PageResponseDTO.from(responsePage);
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponseDTO getDeveloperById(Long developerId) {
        Developer developer = findDeveloperOrThrow(developerId);
        return DeveloperResponseDTO.from(developer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            return List.of();
        }
        return mapToResponseDTOList(developerRepository.getDeveloperBySkill(skill));
    }

    @Override
    @Transactional
    public DeveloperResponseDTO createDeveloper(
            CreateDeveloperRequestDTO createDeveloperRequestDTO) {
        String email = createDeveloperRequestDTO.getEmail();
        String phoneNumber = createDeveloperRequestDTO.getPhoneNumber();

        Optional<Developer> developerSearchByEmail = developerRepository.findByEmail(email);
        if (developerSearchByEmail.isPresent()) {
            throw new DuplicateResourceException("Developer", "email", email);
        }

        Optional<Developer> developerSearchByPhoneNumber = developerRepository.findByPhoneNumber(phoneNumber);
        if (developerSearchByPhoneNumber.isPresent()) {
            throw new DuplicateResourceException("Developer", "phoneNumber", phoneNumber);
        }

        List<Skill> skills = resolveSkillsByIds(createDeveloperRequestDTO.getSkillIds());

        Developer newDeveloper = new Developer();
        newDeveloper.setName(createDeveloperRequestDTO.getName());
        newDeveloper.setEmail(email);
        newDeveloper.setPhoneNumber(phoneNumber);
        newDeveloper.setBio(createDeveloperRequestDTO.getBio());
        newDeveloper.setGitHubURL(createDeveloperRequestDTO.getGithubUrl());
        newDeveloper.setLinkedInURL(createDeveloperRequestDTO.getLinkedInUrl());
        newDeveloper.setYearsOfExperience(createDeveloperRequestDTO.getYearsOfExperience());
        newDeveloper.setSkills(skills);

        Developer savedDeveloper = developerRepository.save(newDeveloper);
        return DeveloperResponseDTO.from(savedDeveloper);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(
            Long developerId,
            UpdateDeveloperRequestDTO updateDeveloperRequestDTO) {
        Developer existing = findDeveloperOrThrow(developerId);

        String email = updateDeveloperRequestDTO.getEmail();
        String phoneNumber = updateDeveloperRequestDTO.getPhoneNumber();
        validateUniqueContactForUpdate(developerId, email, phoneNumber);

        List<Skill> skills = resolveSkillsByIds(updateDeveloperRequestDTO.getSkillIds());

        existing.setName(updateDeveloperRequestDTO.getName());
        existing.setEmail(email);
        existing.setPhoneNumber(phoneNumber);
        existing.setBio(updateDeveloperRequestDTO.getBio());
        existing.setGitHubURL(updateDeveloperRequestDTO.getGithubUrl());
        existing.setLinkedInURL(updateDeveloperRequestDTO.getLinkedInUrl());
        existing.setYearsOfExperience(updateDeveloperRequestDTO.getYearsOfExperience());
        replaceSkills(existing, skills);
        existing.setUpdatedAt(LocalDateTime.now());

        Developer savedDeveloper = developerRepository.saveAndFlush(existing);
        return DeveloperResponseDTO.from(savedDeveloper);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(
            Long developerId,
            PatchDeveloperRequestDTO patchDeveloperRequestDTO) {
        Developer existing = findDeveloperOrThrow(developerId);

        if (!hasAnyProvidedField(patchDeveloperRequestDTO)) {
            return DeveloperResponseDTO.from(existing);
        }

        requireNonBlankIfProvided(patchDeveloperRequestDTO.hasName(), patchDeveloperRequestDTO.getName(), "name");
        requireNonBlankIfProvided(patchDeveloperRequestDTO.hasEmail(), patchDeveloperRequestDTO.getEmail(), "email");
        requireNonBlankIfProvided(patchDeveloperRequestDTO.hasPhoneNumber(), patchDeveloperRequestDTO.getPhoneNumber(), "phoneNumber");
        requireNonBlankIfProvided(patchDeveloperRequestDTO.hasBio(), patchDeveloperRequestDTO.getBio(), "bio");
        if (patchDeveloperRequestDTO.hasYearsOfExperience()
                && patchDeveloperRequestDTO.getYearsOfExperience() == null) {
            throw new BadRequestException("yearsOfExperience must not be null");
        }

        String emailToCheck = patchDeveloperRequestDTO.hasEmail()
                ? patchDeveloperRequestDTO.getEmail()
                : null;
        String phoneToCheck = patchDeveloperRequestDTO.hasPhoneNumber()
                ? patchDeveloperRequestDTO.getPhoneNumber()
                : null;
        validateUniqueContactForUpdate(developerId, emailToCheck, phoneToCheck);

        List<Skill> resolvedSkills = patchDeveloperRequestDTO.hasSkillIds()
                ? resolveSkillsByIds(patchDeveloperRequestDTO.getSkillIds())
                : null;

        if (patchDeveloperRequestDTO.hasName()) {
            existing.setName(patchDeveloperRequestDTO.getName());
        }
        if (emailToCheck != null) {
            existing.setEmail(emailToCheck);
        }
        if (phoneToCheck != null) {
            existing.setPhoneNumber(phoneToCheck);
        }
        if (patchDeveloperRequestDTO.hasBio()) {
            existing.setBio(patchDeveloperRequestDTO.getBio());
        }
        if (patchDeveloperRequestDTO.hasGithubUrl()) {
            existing.setGitHubURL(patchDeveloperRequestDTO.getGithubUrl());
        }
        if (patchDeveloperRequestDTO.hasLinkedInUrl()) {
            existing.setLinkedInURL(patchDeveloperRequestDTO.getLinkedInUrl());
        }
        if (patchDeveloperRequestDTO.hasYearsOfExperience()) {
            existing.setYearsOfExperience(patchDeveloperRequestDTO.getYearsOfExperience());
        }
        if (patchDeveloperRequestDTO.hasSkillIds()) {
            replaceSkills(existing, resolvedSkills);
        }
        existing.setUpdatedAt(LocalDateTime.now());

        Developer savedDeveloper = developerRepository.saveAndFlush(existing);
        return DeveloperResponseDTO.from(savedDeveloper);
    }

    private boolean hasAnyProvidedField(PatchDeveloperRequestDTO dto) {
        return dto.hasName()
                || dto.hasEmail()
                || dto.hasPhoneNumber()
                || dto.hasBio()
                || dto.hasGithubUrl()
                || dto.hasLinkedInUrl()
                || dto.hasYearsOfExperience()
                || dto.hasSkillIds();
    }

    private Developer findDeveloperOrThrow(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Developer", "id", developerId
                ));
    }

    private void validateUniqueContactForUpdate(Long developerId, String email, String phoneNumber) {
        if (email != null && developerRepository.existsByEmailAndDeveloperIdNot(email, developerId)) {
            throw new DuplicateResourceException("Developer", "email", email);
        }
        if (phoneNumber != null && developerRepository.existsByPhoneNumberAndDeveloperIdNot(phoneNumber, developerId)) {
            throw new DuplicateResourceException("Developer", "phoneNumber", phoneNumber);
        }
    }

    private List<Skill> resolveSkillsByIds(List<Long> skillIds) {
        if (skillIds == null || skillIds.isEmpty()) {
            return new ArrayList<>();
        }

        Set<Long> uniqueIds = new LinkedHashSet<>();
        for (Long skillId : skillIds) {
            if (skillId == null) {
                throw new BadRequestException("skillIds must not contain null values");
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
            throw new BadRequestException("Invalid or unknown skill IDs: " + missingIds);
        }

        return new ArrayList<>(foundSkills);
    }

    private void replaceSkills(Developer target, List<Skill> skills) {
        if (target.getSkills() == null) {
            target.setSkills(new ArrayList<>());
        } else {
            target.getSkills().clear();
        }
        if (skills != null && !skills.isEmpty()) {
            target.addSkills(skills);
        }
    }

    private List<DeveloperResponseDTO> mapToResponseDTOList(List<Developer> developers) {
        return developers.stream()
                .map(DeveloperResponseDTO::from)
                .toList();
    }

    private void requireNonBlankIfProvided(boolean provided, String value, String fieldName) {
        if (provided && (value == null || value.isBlank())) {
            throw new BadRequestException(fieldName + " must not be null or blank");
        }
    }
}
