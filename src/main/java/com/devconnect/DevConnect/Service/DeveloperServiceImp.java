package com.devconnect.DevConnect.Service;

import com.devconnect.DevConnect.DTO.DeveloperCreateRequest;
import com.devconnect.DevConnect.DTO.DeveloperPatchRequest;
import com.devconnect.DevConnect.DTO.DeveloperPutRequest;
import com.devconnect.DevConnect.DTO.DeveloperResponse;
import com.devconnect.DevConnect.Model.Developer;
import com.devconnect.DevConnect.Repository.DeveloperRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
public class DeveloperServiceImp implements DeveloperService {

    private final DeveloperRepository developerRepository;

    public DeveloperServiceImp(DeveloperRepository developerRepository) {
        this.developerRepository = developerRepository;
    }

    @Override
    @Transactional
    public DeveloperResponse createDeveloper(DeveloperCreateRequest request) {
        if (request.getName() == null || request.getEmail() == null || request.getPhoneNumber() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "name, email, and phoneNumber are required");
        }
        if (developerRepository.existsByEmail(request.getEmail())
                || developerRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Developer with this email or phoneNumber already exists");
        }

        Developer developer = new Developer();
        developer.setName(request.getName());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setEmail(request.getEmail());
        developer.setBio(request.getBio());
        developer.setCity(request.getCity());
        developer.setSkills(request.getSkills());
        developer.setLinkedInURL(request.getLinkedInURL());
        developer.setGithubInURL(request.getGithubInURL());
        developer.setYearsOfExperience(request.getYearsOfExperience());

        Developer saved = developerRepository.save(developer);
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getAllDevelopers() {
        return developerRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponse getDeveloperById(Long id) {
        Developer developer = findDeveloperOrThrow(id);
        return toResponse(developer);
    }

    @Override
    @Transactional
    public DeveloperResponse replaceDeveloper(Long id, DeveloperPutRequest request) {
        Developer existing = findDeveloperOrThrow(id);

        if (request.getName() == null || request.getEmail() == null || request.getPhoneNumber() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "name, email, and phoneNumber are required");
        }
        if (developerRepository.existsByEmailAndIdNot(request.getEmail(), id)
                || developerRepository.existsByPhoneNumberAndIdNot(request.getPhoneNumber(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email or phoneNumber already belongs to another developer");
        }

        existing.setName(request.getName());
        existing.setPhoneNumber(request.getPhoneNumber());
        existing.setEmail(request.getEmail());
        existing.setBio(request.getBio());
        existing.setCity(request.getCity());
        existing.setSkills(request.getSkills());
        existing.setLinkedInURL(request.getLinkedInURL());
        existing.setGithubInURL(request.getGithubInURL());
        existing.setYearsOfExperience(request.getYearsOfExperience());

        Developer saved = developerRepository.save(existing);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public DeveloperResponse updateDeveloper(Long id, DeveloperPatchRequest request) {
        Developer existing = findDeveloperOrThrow(id);

        if (request.getEmail() != null && developerRepository.existsByEmailAndIdNot(request.getEmail(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already belongs to another developer");
        }
        if (request.getPhoneNumber() != null && developerRepository.existsByPhoneNumberAndIdNot(request.getPhoneNumber(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Phone number already belongs to another developer");
        }

        if (request.getName() != null) {
            existing.setName(request.getName());
        }
        if (request.getPhoneNumber() != null) {
            existing.setPhoneNumber(request.getPhoneNumber());
        }
        if (request.getEmail() != null) {
            existing.setEmail(request.getEmail());
        }
        if (request.getBio() != null) {
            existing.setBio(request.getBio());
        }
        if (request.getCity() != null) {
            existing.setCity(request.getCity());
        }
        if (request.getSkills() != null) {
            existing.setSkills(request.getSkills());
        }
        if (request.getLinkedInURL() != null) {
            existing.setLinkedInURL(request.getLinkedInURL());
        }
        if (request.getGithubInURL() != null) {
            existing.setGithubInURL(request.getGithubInURL());
        }
        if (request.getYearsOfExperience() != null) {
            existing.setYearsOfExperience(request.getYearsOfExperience());
        }

        Developer saved = developerRepository.save(existing);
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getDevelopersBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            return List.of();
        }
        return developerRepository.findBySkill(skill.trim()).stream()
                .map(this::toResponse)
                .toList();
    }

    private Developer findDeveloperOrThrow(Long id) {
        return developerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found with id: " + id));
    }

    private DeveloperResponse toResponse(Developer developer) {
        DeveloperResponse response = new DeveloperResponse();
        response.setId(developer.getId());
        response.setName(developer.getName());
        response.setPhoneNumber(developer.getPhoneNumber());
        response.setEmail(developer.getEmail());
        response.setBio(developer.getBio());
        response.setCity(developer.getCity());
        response.setSkills(developer.getSkills() != null ? new ArrayList<>(developer.getSkills()) : new ArrayList<>());
        response.setLinkedInURL(developer.getLinkedInURL());
        response.setGithubInURL(developer.getGithubInURL());
        response.setYearsOfExperience(developer.getYearsOfExperience());
        response.setCreatedAt(developer.getCreatedAt());
        return response;
    }
}
