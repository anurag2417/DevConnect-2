package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectPatchRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.InvalidSkillException;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository,
                              SkillRepository skillRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getAllProjects() {
        return projectRepository.findAll().stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ProjectResponseDTO> getProjectById(Long id) {
        return projectRepository.findById(id).map(ProjectResponseDTO::from);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        return projectRepository.findByTechStackSkillName(skill).stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long id) {
        return projectRepository.findByOwnerDeveloperId(id).stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    @Override
    public Optional<ProjectResponseDTO> createProject(CreateProjectRequestDTO request) {
        Optional<Developer> owner = developerRepository.findById(request.getOwnerId());
        if (owner.isEmpty()) {
            return Optional.empty();
        }

        Project project = new Project();
        project.setProjectTitle(request.getProjectTitle());
        project.setDescription(request.getDescription());
        project.setOwner(owner.get());
        project.setGithubUrl(request.getGithubUrl());
        project.setTechStack(resolveSkills(request.getTechStack()));
        return Optional.of(ProjectResponseDTO.from(projectRepository.save(project)));
    }

    @Override
    public Optional<ProjectResponseDTO> replaceProject(Long id, UpdateProjectRequestDTO request) {
        Optional<Project> foundProject = projectRepository.findById(id);
        Optional<Developer> owner = developerRepository.findById(request.getOwnerId());
        if (foundProject.isEmpty() || owner.isEmpty()) {
            return Optional.empty();
        }

        Project project = foundProject.get();
        project.setProjectTitle(request.getProjectTitle());
        project.setDescription(request.getDescription());
        project.setOwner(owner.get());
        project.setGithubUrl(request.getGithubUrl());
        project.setTechStack(resolveSkills(request.getTechStack()));
        return Optional.of(ProjectResponseDTO.from(projectRepository.save(project)));
    }

    @Override
    public Optional<ProjectResponseDTO> updateProject(Long id, ProjectPatchRequestDTO request) {
        Optional<Project> foundProject = projectRepository.findById(id);
        if (foundProject.isEmpty()) {
            return Optional.empty();
        }

        Project project = foundProject.get();
        if (request.getOwnerId() != null) {
            Optional<Developer> owner = developerRepository.findById(request.getOwnerId());
            if (owner.isEmpty()) {
                return Optional.empty();
            }
            project.setOwner(owner.get());
        }
        if (request.getProjectTitle() != null) project.setProjectTitle(request.getProjectTitle());
        if (request.getDescription() != null) project.setDescription(request.getDescription());
        if (request.getGithubUrl() != null) project.setGithubUrl(request.getGithubUrl());
        if (request.getTechStack() != null) project.setTechStack(resolveSkills(request.getTechStack()));
        return Optional.of(ProjectResponseDTO.from(projectRepository.save(project)));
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
