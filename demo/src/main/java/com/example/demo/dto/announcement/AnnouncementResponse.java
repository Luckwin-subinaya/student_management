package com.example.demo.dto.announcement;

import java.time.Instant;

public record AnnouncementResponse(
        Long id,
        String message,
        String postedBy,
        String departmentName,
        Instant createdAt
) {
}
