package com.jobtracker.repository;

import com.jobtracker.entity.ApplicationStatus;
import com.jobtracker.entity.JobApplication;
import com.jobtracker.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {

    List<JobApplication> findByUserOrderByCreatedAtDesc(User user);

    List<JobApplication> findByUserAndStatusOrderByCreatedAtDesc(User user, ApplicationStatus status);

    @Query(value = "SELECT * FROM job_applications j WHERE j.user_id = :#{#user.id} AND " +
                   "(LOWER(j.company) LIKE LOWER(CONCAT('%', :kw, '%')) OR " +
                   "LOWER(j.role) LIKE LOWER(CONCAT('%', :kw, '%'))) " +
                   "ORDER BY j.created_at DESC",
           nativeQuery = true)
    List<JobApplication> searchByKeyword(@Param("user") User user, @Param("kw") String keyword);

    long countByUserAndStatus(User user, ApplicationStatus status);

    long countByUser(User user);

    // For scheduler: jobs where followUpDate is today or earlier and reminder not yet sent
    List<JobApplication> findByFollowUpDateLessThanEqualAndFollowUpSentFalse(LocalDate date);

    // Stats: count per status for a user
    @Query("SELECT j.status, COUNT(j) FROM JobApplication j WHERE j.user = :user GROUP BY j.status")
    List<Object[]> countByStatusForUser(@Param("user") User user);

    // Recent activity: last 5 updated jobs
    @Query("SELECT j FROM JobApplication j WHERE j.user = :user ORDER BY j.updatedAt DESC")
    List<JobApplication> findRecentByUser(@Param("user") User user,
                                           org.springframework.data.domain.Pageable pageable);
}
