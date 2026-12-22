package com.chetanbanakar.portfolio.controller;

import com.chetanbanakar.portfolio.dto.ProjectDto;
import com.chetanbanakar.portfolio.service.ProfileService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {

    private final ProfileService profileService;

    public ProjectController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping
    public List<ProjectDto> listProjects() {
        return profileService.getProjects();
    }

    @GetMapping("/{id}")
    public ProjectDto getProject(@PathVariable String id) {
        return profileService.getProjectById(id);
    }
}
