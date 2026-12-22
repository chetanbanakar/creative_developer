package com.chetanbanakar.portfolio.service;

import com.chetanbanakar.portfolio.dto.ProfileSummaryResponse;
import com.chetanbanakar.portfolio.dto.ProjectDto;
import com.chetanbanakar.portfolio.exception.ResourceNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ProfileService {

    private final List<ProjectDto> projects = List.of(
            new ProjectDto(
                    "ezy-day",
                    "Ezy-Day",
                    "Backend Platform",
                    "Asset management and enterprise field service backend for road/highway management, healthcare, and campus operations with REST APIs, offline sync, and server-driven configurable inspections.",
                    List.of("Java 17", "Spring Boot", "REST APIs", "Offline Sync"),
                    "India & Australia"
            ),
            new ProjectDto(
                    "ismart",
                    "ISmart",
                    "Native Android",
                    "Modular Java Android app supporting field planning, permit and shutdown management, offline maps with Mapbox GPS, push notifications, and enterprise integrations (SAP, Service Fusion).",
                    List.of("Android Java", "MVVM", "Mapbox GPS", "SAP", "Service Fusion"),
                    "Google Play Store"
            ),
            new ProjectDto(
                    "ezy-forms",
                    "Ezy-Forms",
                    "Backend & Android",
                    "Digital forms platform for field operations and compliance with a dynamic server-driven mobile form engine, offline bulk sync, GPS tagging, e-signatures, validation checks (~30% higher accuracy), and reporting APIs.",
                    List.of("Spring Boot", "Android Java", "Room (SQLite)", "e-Signature"),
                    "Enterprise Platform"
            )
    );

    public ProfileSummaryResponse getProfileSummary() {
        return new ProfileSummaryResponse(
                "Chetan Banakar",
                "Software Engineer — Java Backend & Native Android",
                "Bengaluru, India",
                "~6 years",
                List.of("Java 8/17", "Spring Boot", "Microservices", "REST APIs", "Android SDK", "MVVM", "PostgreSQL", "Couchbase", "Room (SQLite)"),
                List.of("Asset Management", "Field Operations", "Healthcare", "Enterprise Integrations"),
                "Offline-first synchronisation, multithreaded processing, and scalable APIs",
                "https://github.com/chetanbanakar",
                "https://www.linkedin.com/in/chetanbanakar17"
        );
    }

    public List<ProjectDto> getProjects() {
        return projects;
    }

    public ProjectDto getProjectById(String id) {
        return projects.stream()
                .filter(project -> project.id().equalsIgnoreCase(id))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + id));
    }
}
