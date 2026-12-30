package com.example.hr_management_system.dto;

import java.time.LocalDateTime;

public record ErrorResponse (
        LocalDateTime timeStamp,
        int status,
        String error,
        String message,
        String path
) {
}
