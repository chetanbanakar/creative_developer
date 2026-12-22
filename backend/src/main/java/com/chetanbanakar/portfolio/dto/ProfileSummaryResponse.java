package com.chetanbanakar.portfolio.dto;

import java.util.List;

public record ProfileSummaryResponse(
        String engineer,
        String title,
        String location,
        String experience,
        List<String> coreStack,
        List<String> domains,
        String focus,
        String github,
        String linkedin
) {
}
