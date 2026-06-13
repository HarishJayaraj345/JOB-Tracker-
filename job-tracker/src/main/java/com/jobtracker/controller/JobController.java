package com.jobtracker.controller;

import com.jobtracker.dto.JobDto;
import com.jobtracker.entity.ApplicationStatus;
import com.jobtracker.service.JobService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
public class JobController {

    private final JobService jobService;

    @PostMapping
    public ResponseEntity<?> create(
            @Valid @RequestBody JobDto.CreateRequest req,
            @AuthenticationPrincipal UserDetails user) {
        try {
            return ResponseEntity.ok(jobService.create(user.getUsername(), req));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<?> getAll(
            @AuthenticationPrincipal UserDetails user,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) ApplicationStatus status) {
        return ResponseEntity.ok(jobService.getAll(user.getUsername(), keyword, status));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails user) {
        try {
            return ResponseEntity.ok(jobService.getById(user.getUsername(), id));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(
            @PathVariable Long id,
            @RequestBody JobDto.UpdateRequest req,
            @AuthenticationPrincipal UserDetails user) {
        try {
            return ResponseEntity.ok(jobService.update(user.getUsername(), id, req));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // PATCH /api/jobs/{id}/status  — used by Kanban drag-and-drop
    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(
            @PathVariable Long id,
            @RequestBody JobDto.StatusUpdateRequest req,
            @AuthenticationPrincipal UserDetails user) {
        try {
            return ResponseEntity.ok(jobService.updateStatus(user.getUsername(), id, req.getStatus()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails user) {
        try {
            jobService.delete(user.getUsername(), id);
            return ResponseEntity.ok(Map.of("message", "Deleted"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/stats")
    public ResponseEntity<?> stats(@AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(jobService.getStats(user.getUsername()));
    }

    @GetMapping("/recent")
    public ResponseEntity<?> recent(@AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(jobService.getRecent(user.getUsername()));
    }
}
