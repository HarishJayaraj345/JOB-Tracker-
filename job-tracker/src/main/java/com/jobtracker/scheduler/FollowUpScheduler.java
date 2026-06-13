package com.jobtracker.scheduler;

import com.jobtracker.entity.JobApplication;
import com.jobtracker.repository.JobApplicationRepository;
import com.jobtracker.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class FollowUpScheduler {

    private final JobApplicationRepository jobRepo;
    private final EmailService emailService;

    // Runs every day at 9:00 AM
    @Scheduled(cron = "0 0 9 * * *")
    public void sendFollowUpReminders() {
        log.info("Running follow-up reminder scheduler...");

        List<JobApplication> dueJobs =
                jobRepo.findByFollowUpDateLessThanEqualAndFollowUpSentFalse(LocalDate.now());

        log.info("Found {} jobs due for follow-up", dueJobs.size());

        for (JobApplication job : dueJobs) {
            emailService.sendFollowUpReminder(job);
            job.setFollowUpSent(true);
            jobRepo.save(job);
        }
    }
}
