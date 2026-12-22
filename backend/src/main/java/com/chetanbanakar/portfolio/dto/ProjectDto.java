package com.chetanbanakar.portfolio.dto;

import java.util.List;

public record ProjectDto(
        String id,
        String name,
        String category,
        String description,
        List<String> technologies,
        String deployment
) {
}
