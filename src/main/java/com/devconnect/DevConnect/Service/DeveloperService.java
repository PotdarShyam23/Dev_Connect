package com.devconnect.DevConnect.Service;

import com.devconnect.DevConnect.DTO.DeveloperCreateRequest;
import com.devconnect.DevConnect.DTO.DeveloperPatchRequest;
import com.devconnect.DevConnect.DTO.DeveloperPutRequest;
import com.devconnect.DevConnect.DTO.DeveloperResponse;

import java.util.List;

public interface DeveloperService {

    DeveloperResponse createDeveloper(DeveloperCreateRequest request);

    List<DeveloperResponse> getAllDevelopers();

    DeveloperResponse getDeveloperById(Long id);

    DeveloperResponse replaceDeveloper(Long id, DeveloperPutRequest request);

    DeveloperResponse updateDeveloper(Long id, DeveloperPatchRequest request);

    List<DeveloperResponse> getDevelopersBySkill(String skill);
}
