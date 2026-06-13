package com.jobtracker.service;

import com.jobtracker.dto.JobDto;
import com.jobtracker.entity.*;
import com.jobtracker.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class JobService {

    private final JobApplicationRepository jobRepo;
    private final UserRepository userRepo;

    private User getUser(String username) {
        return userRepo.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }

    private JobDto.JobResponse toResponse(JobApplication j) {
        return JobDto.JobResponse.builder()
                .id(j.getId())
                .company(j.getCompany())
                .role(j.getRole())
                .jobUrl(j.getJobUrl())
                .appliedDate(j.getAppliedDate())
                .status(j.getStatus())
                .notes(j.getNotes())
                .salary(j.getSalary())
                .location(j.getLocation())
                .followUpDate(j.getFollowUpDate())
                .followUpSent(j.isFollowUpSent())
                .createdAt(j.getCreatedAt())
                .updatedAt(j.getUpdatedAt())
                .build();
    }

    public JobDto.JobResponse create(String username, JobDto.CreateRequest req) {
        User user = getUser(username);
        JobApplication job = JobApplication.builder()
                .company(req.getCompany())
                .role(req.getRole())
                .jobUrl(req.getJobUrl())
                .appliedDate(req.getAppliedDate())
                .status(req.getStatus() != null ? req.getStatus() : ApplicationStatus.APPLIED)
                .notes(req.getNotes())
                .salary(req.getSalary())
                .location(req.getLocation())
                .followUpDate(req.getFollowUpDate())
                .followUpSent(false)
                .user(user)
                .build();
        return toResponse(jobRepo.save(job));
    }

    public List<JobDto.JobResponse> getAll(String username, String keyword, ApplicationStatus status) {
        User user = getUser(username);
        List<JobApplication> jobs;

        if (keyword != null && !keyword.isBlank()) {
            jobs = jobRepo.searchByKeyword(user, keyword.trim());
        } else if (status != null) {
            jobs = jobRepo.findByUserAndStatusOrderByCreatedAtDesc(user, status);
        } else {
            jobs = jobRepo.findByUserOrderByCreatedAtDesc(user);
        }
        return jobs.stream().map(this::toResponse).toList();
    }

    public JobDto.JobResponse getById(String username, Long id) {
        User user = getUser(username);
        JobApplication job = findOwned(user, id);
        return toResponse(job);
    }

    public JobDto.JobResponse update(String username, Long id, JobDto.UpdateRequest req) {
        User user = getUser(username);
        JobApplication job = findOwned(user, id);

        if (req.getCompany() != null)     job.setCompany(req.getCompany());
        if (req.getRole() != null)        job.setRole(req.getRole());
        if (req.getJobUrl() != null)      job.setJobUrl(req.getJobUrl());
        if (req.getAppliedDate() != null) job.setAppliedDate(req.getAppliedDate());
        if (req.getStatus() != null)      job.setStatus(req.getStatus());
        if (req.getNotes() != null)       job.setNotes(req.getNotes());
        if (req.getSalary() != null)      job.setSalary(req.getSalary());
        if (req.getLocation() != null)    job.setLocation(req.getLocation());
        if (req.getFollowUpDate() != null) {
            job.setFollowUpDate(req.getFollowUpDate());
            job.setFollowUpSent(false); // reset reminder when date changes
        }

        return toResponse(jobRepo.save(job));
    }

    public JobDto.JobResponse updateStatus(String username, Long id, ApplicationStatus status) {
        User user = getUser(username);
        JobApplication job = findOwned(user, id);
        job.setStatus(status);
        return toResponse(jobRepo.save(job));
    }

    public void delete(String username, Long id) {
        User user = getUser(username);
        JobApplication job = findOwned(user, id);
        jobRepo.delete(job);
    }

    public JobDto.StatsResponse getStats(String username) {
        User user = getUser(username);
        long total      = jobRepo.countByUser(user);
        long applied    = jobRepo.countByUserAndStatus(user, ApplicationStatus.APPLIED);
        long interview  = jobRepo.countByUserAndStatus(user, ApplicationStatus.INTERVIEW);
        long offer      = jobRepo.countByUserAndStatus(user, ApplicationStatus.OFFER);
        long rejected   = jobRepo.countByUserAndStatus(user, ApplicationStatus.REJECTED);
        long withdrawn  = jobRepo.countByUserAndStatus(user, ApplicationStatus.WITHDRAWN);

        double responseRate = total > 0 ? (double)(interview + offer) / total * 100 : 0;
        double offerRate    = total > 0 ? (double) offer / total * 100 : 0;

        return JobDto.StatsResponse.builder()
                .total(total).applied(applied).interview(interview)
                .offer(offer).rejected(rejected).withdrawn(withdrawn)
                .responseRate(Math.round(responseRate * 10.0) / 10.0)
                .offerRate(Math.round(offerRate * 10.0) / 10.0)
                .build();
    }

    public List<JobDto.JobResponse> getRecent(String username) {
        User user = getUser(username);
        return jobRepo.findRecentByUser(user, PageRequest.of(0, 5))
                .stream().map(this::toResponse).toList();
    }

    private JobApplication findOwned(User user, Long id) {
        JobApplication job = jobRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Job not found"));
        if (!job.getUser().getId().equals(user.getId()))
            throw new RuntimeException("Access denied");
        return job;
    }
}
