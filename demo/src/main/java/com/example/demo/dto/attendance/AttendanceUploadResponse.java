package com.example.demo.dto.attendance;

import java.util.List;

public record AttendanceUploadResponse(
        SemesterResponse semester, List<AttendanceSummaryResponse> students) {
}
