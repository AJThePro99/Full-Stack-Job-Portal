package com.aadith.jobportal.repository;

import com.aadith.jobportal.model.Job;
import com.aadith.jobportal.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface JobRepository extends JpaRepository<Job, Long> {
    List<Job> findByEmployer(User employer);
    List<Job> findByTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase(String title, String category);
}
