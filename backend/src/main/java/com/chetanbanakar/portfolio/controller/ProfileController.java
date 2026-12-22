package com.chetanbanakar.portfolio.controller;

import com.chetanbanakar.portfolio.dto.ProfileSummaryResponse;
import com.chetanbanakar.portfolio.service.ProfileService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/profile")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping
    public ProfileSummaryResponse summary() {
        return profileService.getProfileSummary();
    }
}
