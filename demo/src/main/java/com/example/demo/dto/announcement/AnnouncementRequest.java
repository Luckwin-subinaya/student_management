package com.example.demo.dto.announcement;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AnnouncementRequest(
        @NotBlank(message = "Message is required")
        @Size(max = 1000, message = "Message must be 1000 characters or fewer")
        String message
) {
}
