package com.devconnect.DevConnect.Controller;

import com.devconnect.DevConnect.DTO.DeveloperCreateRequest;
import com.devconnect.DevConnect.DTO.DeveloperPatchRequest;
import com.devconnect.DevConnect.DTO.DeveloperPutRequest;
import com.devconnect.DevConnect.DTO.DeveloperResponse;
import com.devconnect.DevConnect.Service.DeveloperService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/developers")
public class DeveloperController {

    private final DeveloperService developerService;

    public DeveloperController(DeveloperService developerService) {
        this.developerService = developerService;
    }

    @PostMapping
    public ResponseEntity<DeveloperResponse> createDeveloper(@RequestBody DeveloperCreateRequest request) {
        DeveloperResponse created = developerService.createDeveloper(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<List<DeveloperResponse>> getAllDevelopers() {
        return ResponseEntity.ok(developerService.getAllDevelopers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<DeveloperResponse> getDeveloperById(@PathVariable Long id) {
        return ResponseEntity.ok(developerService.getDeveloperById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DeveloperResponse> replaceDeveloper(
            @PathVariable Long id,
            @RequestBody DeveloperPutRequest request) {
        return ResponseEntity.ok(developerService.replaceDeveloper(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<DeveloperResponse> updateDeveloper(
            @PathVariable Long id,
            @RequestBody DeveloperPatchRequest request) {
        return ResponseEntity.ok(developerService.updateDeveloper(id, request));
    }

    @GetMapping("/search")
    public ResponseEntity<List<DeveloperResponse>> getDevelopersBySkill(@RequestParam String skill) {
        return ResponseEntity.ok(developerService.getDevelopersBySkill(skill));
    }
}
