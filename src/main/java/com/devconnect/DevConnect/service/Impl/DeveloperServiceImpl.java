package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperPatchRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperConflictException;
import com.devconnect.DevConnect.service.DeveloperService;
import com.devconnect.DevConnect.service.InvalidSkillException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerRepository.findAll().stream()
                .map(DeveloperResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DeveloperResponseDTO> getDeveloperById(Long developerId) {
        return developerRepository.findById(developerId).map(DeveloperResponseDTO::from);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        return developerRepository.getDeveloperBySkill(skill).stream()
                .map(DeveloperResponseDTO::from)
                .toList();
    }

    @Override
    public DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO request) {
        if (developerRepository.existsByEmailOrPhoneNumber(request.getEmail(), request.getPhoneNumber())) {
            throw new DeveloperConflictException();
        }

        Developer developer = new Developer();
        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setLinkedInURL(request.getLinkedInUrl());
        developer.setGitHubURL(request.getGithubUrl());
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setSkills(resolveSkills(request.getSkills()));

        return DeveloperResponseDTO.from(developerRepository.save(developer));
    }

    @Override
    public Optional<DeveloperResponseDTO> replaceDeveloper(Long id, UpdateDeveloperRequestDTO request) {
        Optional<Developer> foundDeveloper = developerRepository.findById(id);
        if (foundDeveloper.isEmpty()) {
            return Optional.empty();
        }

        Developer developer = foundDeveloper.get();
        ensureContactDetailsAvailable(request.getEmail(), request.getPhoneNumber(), id);
        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setLinkedInURL(request.getLinkedInUrl());
        developer.setGitHubURL(request.getGithubUrl());
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setSkills(resolveSkills(request.getSkills()));

        return Optional.of(DeveloperResponseDTO.from(developerRepository.save(developer)));
    }

    @Override
    public Optional<DeveloperResponseDTO> updateDeveloper(Long id, DeveloperPatchRequestDTO request) {
        Optional<Developer> foundDeveloper = developerRepository.findById(id);
        if (foundDeveloper.isEmpty()) {
            return Optional.empty();
        }

        Developer developer = foundDeveloper.get();
        if (request.getEmail() != null || request.getPhoneNumber() != null) {
            String email = request.getEmail() == null ? developer.getEmail() : request.getEmail();
            String phone = request.getPhoneNumber() == null ? developer.getPhoneNumber() : request.getPhoneNumber();
            ensureContactDetailsAvailable(email, phone, id);
        }

        if (request.getName() != null) developer.setName(request.getName());
        if (request.getEmail() != null) developer.setEmail(request.getEmail());
        if (request.getPhoneNumber() != null) developer.setPhoneNumber(request.getPhoneNumber());
        if (request.getBio() != null) developer.setBio(request.getBio());
        if (request.getLinkedInUrl() != null) developer.setLinkedInURL(request.getLinkedInUrl());
        if (request.getGithubUrl() != null) developer.setGitHubURL(request.getGithubUrl());
        if (request.getYearsOfExperience() != null) developer.setYearsOfExperience(request.getYearsOfExperience());
        if (request.getSkills() != null) developer.setSkills(resolveSkills(request.getSkills()));

        return Optional.of(DeveloperResponseDTO.from(developerRepository.save(developer)));
    }

    private void ensureContactDetailsAvailable(String email, String phoneNumber, Long developerId) {
        if (developerRepository.existsByEmailAndDeveloperIdNot(email, developerId)
                || developerRepository.existsByPhoneNumberAndDeveloperIdNot(phoneNumber, developerId)) {
            throw new DeveloperConflictException();
        }
    }

    private List<Skill> resolveSkills(List<String> skillNames) {
        List<Skill> skills = new ArrayList<>();
        if (skillNames == null) {
            return skills;
        }
        for (String skillName : skillNames) {
            Skill skill = skillRepository.findByNameIgnoreCase(skillName)
                    .orElseThrow(() -> new InvalidSkillException(skillName));
            if (skills.stream().noneMatch(existing -> existing.getId().equals(skill.getId()))) {
                skills.add(skill);
            }
        }
        return skills;
    }
}
