package com.jobtracker.dto;

import com.jobtracker.entity.ApplicationStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

public class JobDto {

    @Getter @Setter
    public static class CreateRequest {
        @NotBlank(message = "Company is required")
        private String company;

        @NotBlank(message = "Role is required")
        private String role;

        private String jobUrl;
        private LocalDate appliedDate;
        private ApplicationStatus status;
        private String notes;
        private String salary;
        private String location;
        private LocalDate followUpDate;
    }

    @Getter @Setter
    public static class UpdateRequest {
        private String company;
        private String role;
        private String jobUrl;
        private LocalDate appliedDate;
        private ApplicationStatus status;
        private String notes;
        private String salary;
        private String location;
        private LocalDate followUpDate;
    }

    // Used for Kanban drag-and-drop status update only
    @Getter @Setter
    public static class StatusUpdateRequest {
        @NotNull
        private ApplicationStatus status;
    }

    @Getter @Builder
    public static class JobResponse {
        private Long id;
        private String company;
        private String role;
        private String jobUrl;
        private LocalDate appliedDate;
        private ApplicationStatus status;
        private String notes;
        private String salary;
        private String location;
        private LocalDate followUpDate;
        private boolean followUpSent;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }

    @Getter @Builder
    public static class StatsResponse {
        private long total;
        private long applied;
        private long interview;
        private long offer;
        private long rejected;
        private long withdrawn;
        private double responseRate;   // (interview + offer) / total * 100
        private double offerRate;      // offer / total * 100
    }
}
