package com.aadith.jobportal.repository;

import com.aadith.jobportal.model.Application;
import com.aadith.jobportal.model.Job;
import com.aadith.jobportal.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ApplicationRepository extends JpaRepository<Application, Long> {
    List<Application> findByJob(Job job);
    List<Application> findByStudent(User student);
    boolean existsByJobAndStudent(Job job, User student);
}
