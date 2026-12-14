package com.devconnect.DevConnect.Service;

import com.devconnect.DevConnect.DTO.DeveloperSummaryDTO;
import com.devconnect.DevConnect.DTO.ProjectCreateRequest;
import com.devconnect.DevConnect.DTO.ProjectPatchRequest;
import com.devconnect.DevConnect.DTO.ProjectPutRequest;
import com.devconnect.DevConnect.DTO.ProjectResponse;
import com.devconnect.DevConnect.Model.Developer;
import com.devconnect.DevConnect.Model.Project;
import com.devconnect.DevConnect.Repository.DeveloperRepository;
import com.devconnect.DevConnect.Repository.ProjectRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository, DeveloperRepository developerRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
    }

    @Override
    @Transactional
    public ProjectResponse createProject(ProjectCreateRequest request) {
        if (request.getProjectTitle() == null || request.getOwnerId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "projectTitle and ownerId are required");
        }

        Developer owner = findDeveloperOrThrow(request.getOwnerId(), "Owner developer not found with id: ");
        List<Developer> members = resolveMembers(request.getMemberIds());

        Project project = new Project();
        project.setProjectTitle(request.getProjectTitle());
        project.setProjectDescription(request.getProjectDescription());
        project.setSkills(request.getSkills());
        project.setOwner(owner);
        project.setGithubUrl(request.getGithubUrl());
        project.setMembers(members);

        Project saved = projectRepository.save(project);
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getAllProjects() {
        return projectRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponse getProjectById(Long id) {
        Project project = findProjectOrThrow(id);
        return toResponse(project);
    }

    @Override
    @Transactional
    public ProjectResponse replaceProject(Long id, ProjectPutRequest request) {
        Project existing = findProjectOrThrow(id);

        if (request.getProjectTitle() == null || request.getOwnerId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "projectTitle and ownerId are required");
        }

        Developer owner = findDeveloperOrThrow(request.getOwnerId(), "Owner developer not found with id: ");
        List<Developer> members = resolveMembers(request.getMemberIds());

        existing.setProjectTitle(request.getProjectTitle());
        existing.setProjectDescription(request.getProjectDescription());
        existing.setSkills(request.getSkills());
        existing.setOwner(owner);
        existing.setGithubUrl(request.getGithubUrl());
        existing.setMembers(members);

        Project saved = projectRepository.save(existing);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public ProjectResponse updateProject(Long id, ProjectPatchRequest request) {
        Project existing = findProjectOrThrow(id);

        if (request.getProjectTitle() != null) {
            existing.setProjectTitle(request.getProjectTitle());
        }
        if (request.getProjectDescription() != null) {
            existing.setProjectDescription(request.getProjectDescription());
        }
        if (request.getSkills() != null) {
            existing.setSkills(request.getSkills());
        }
        if (request.getOwnerId() != null) {
            Developer owner = findDeveloperOrThrow(request.getOwnerId(), "Owner developer not found with id: ");
            existing.setOwner(owner);
        }
        if (request.getGithubUrl() != null) {
            existing.setGithubUrl(request.getGithubUrl());
        }
        if (request.getMemberIds() != null) {
            existing.setMembers(resolveMembers(request.getMemberIds()));
        }

        Project saved = projectRepository.save(existing);
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectsBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            return List.of();
        }
        return projectRepository.findBySkill(skill.trim()).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found with id: " + developerId);
        }
        return projectRepository.findByDeveloperId(developerId).stream()
                .map(this::toResponse)
                .toList();
    }

    private Project findProjectOrThrow(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found with id: " + id));
    }

    private Developer findDeveloperOrThrow(Long id, String messagePrefix) {
        return developerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, messagePrefix + id));
    }

    private List<Developer> resolveMembers(List<Long> memberIds) {
        if (memberIds == null || memberIds.isEmpty()) {
            return new ArrayList<>();
        }
        List<Developer> members = new ArrayList<>();
        for (Long memberId : memberIds) {
            members.add(findDeveloperOrThrow(memberId, "Member developer not found with id: "));
        }
        return members;
    }

    private ProjectResponse toResponse(Project project) {
        ProjectResponse response = new ProjectResponse();
        response.setProjectId(project.getProjectId());
        response.setProjectTitle(project.getProjectTitle());
        response.setProjectDescription(project.getProjectDescription());
        response.setSkills(project.getSkills() != null ? new ArrayList<>(project.getSkills()) : new ArrayList<>());
        response.setOwner(toSummary(project.getOwner()));
        response.setGithubUrl(project.getGithubUrl());

        List<DeveloperSummaryDTO> memberSummaries = new ArrayList<>();
        if (project.getMembers() != null) {
            for (Developer member : project.getMembers()) {
                memberSummaries.add(toSummary(member));
            }
        }
        response.setMembers(memberSummaries);
        response.setCreatedAt(project.getCreatedAt());
        return response;
    }

    private DeveloperSummaryDTO toSummary(Developer developer) {
        if (developer == null) {
            return null;
        }
        return new DeveloperSummaryDTO(developer.getId(), developer.getName(), developer.getEmail());
    }
}
