package com.devconnect.DevConnect.Service;

import com.devconnect.DevConnect.DTO.ProjectCreateRequest;
import com.devconnect.DevConnect.DTO.ProjectPatchRequest;
import com.devconnect.DevConnect.DTO.ProjectPutRequest;
import com.devconnect.DevConnect.DTO.ProjectResponse;

import java.util.List;

public interface ProjectService {

    ProjectResponse createProject(ProjectCreateRequest request);

    List<ProjectResponse> getAllProjects();

    ProjectResponse getProjectById(Long id);

    ProjectResponse replaceProject(Long id, ProjectPutRequest request);

    ProjectResponse updateProject(Long id, ProjectPatchRequest request);

    List<ProjectResponse> getProjectsBySkill(String skill);

    List<ProjectResponse> getProjectsByDeveloperId(Long developerId);
}
