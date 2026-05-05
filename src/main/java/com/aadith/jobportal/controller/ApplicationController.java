package com.aadith.jobportal.controller;

import com.aadith.jobportal.model.Application;
import com.aadith.jobportal.model.Job;
import com.aadith.jobportal.model.User;
import com.aadith.jobportal.repository.ApplicationRepository;
import com.aadith.jobportal.repository.JobRepository;
import com.aadith.jobportal.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class ApplicationController {

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/jobs/{jobId}/apply")
    public String applyForJob(@PathVariable Long jobId, Authentication authentication) {
        User student = userRepository.findByUsername(authentication.getName()).orElse(null);
        Job job = jobRepository.findById(jobId).orElse(null);
        
        if (job != null && student != null) {
            if (!applicationRepository.existsByJobAndStudent(job, student)) {
                Application app = new Application();
                app.setJob(job);
                app.setStudent(student);
                app.setStatus("APPLIED");
                applicationRepository.save(app);
            }
        }
        return "redirect:/applications";
    }

    @GetMapping("/applications")
    public String myApplications(Authentication authentication, Model model) {
        User student = userRepository.findByUsername(authentication.getName()).orElse(null);
        List<Application> apps = applicationRepository.findByStudent(student);
        model.addAttribute("applications", apps);
        return "student-applications";
    }

    @GetMapping("/jobs/{jobId}/applicants")
    public String viewApplicants(@PathVariable Long jobId, Model model) {
        Job job = jobRepository.findById(jobId).orElse(null);
        List<Application> applicants = applicationRepository.findByJob(job);
        model.addAttribute("job", job);
        model.addAttribute("applicants", applicants);
        return "job-applicants";
    }

    @PostMapping("/applications/{appId}/status")
    public String updateStatus(@PathVariable Long appId, @RequestParam String status) {
        Application app = applicationRepository.findById(appId).orElse(null);
        if (app != null) {
            app.setStatus(status);
            applicationRepository.save(app);
            return "redirect:/jobs/" + app.getJob().getId() + "/applicants";
        }
        return "redirect:/dashboard";
    }
}
