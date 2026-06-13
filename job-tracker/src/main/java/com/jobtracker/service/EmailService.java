package com.jobtracker.service;

import com.jobtracker.entity.JobApplication;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Value("${app.base-url}")
    private String baseUrl;

    public void sendFollowUpReminder(JobApplication job) {
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setFrom(fromEmail);
            msg.setTo(job.getUser().getEmail());
            msg.setSubject("⏰ Follow-up reminder: " + job.getRole() + " at " + job.getCompany());
            msg.setText(buildEmailBody(job));
            mailSender.send(msg);
            log.info("Follow-up email sent to {} for job {}", job.getUser().getEmail(), job.getId());
        } catch (Exception e) {
            log.error("Failed to send follow-up email for job {}: {}", job.getId(), e.getMessage());
        }
    }

    private String buildEmailBody(JobApplication job) {
        return String.format("""
                Hi %s,
                
                This is a reminder to follow up on your job application:
                
                  Company  : %s
                  Role     : %s
                  Applied  : %s
                  Status   : %s
                
                Log in to update your application status:
                %s/dashboard
                
                Good luck!
                — Job Application Tracker
                """,
                job.getUser().getUsername(),
                job.getCompany(),
                job.getRole(),
                job.getAppliedDate(),
                job.getStatus(),
                baseUrl
        );
    }
}
