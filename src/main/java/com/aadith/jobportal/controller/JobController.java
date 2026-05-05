package com.aadith.jobportal.controller;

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
@RequestMapping("/jobs")
public class JobController {

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ApplicationRepository applicationRepository;

    @GetMapping
    public String listJobs(@RequestParam(required = false) String search, Model model) {
        List<Job> jobs;
        if (search != null && !search.isEmpty()) {
            jobs = jobRepository.findByTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase(search, search);
            model.addAttribute("search", search);
        } else {
            jobs = jobRepository.findAll();
        }
        model.addAttribute("jobs", jobs);
        return "job-list";
    }

    @GetMapping("/new")
    public String createJobForm(Model model) {
        model.addAttribute("job", new Job());
        return "job-new";
    }

    @PostMapping("/new")
    public String saveJob(@ModelAttribute Job job, Authentication authentication) {
        User employer = userRepository.findByUsername(authentication.getName()).orElse(null);
        job.setEmployer(employer);
        jobRepository.save(job);
        return "redirect:/jobs";
    }

    @GetMapping("/{id}")
    public String viewJob(@PathVariable Long id, Model model, Authentication authentication) {
        Job job = jobRepository.findById(id).orElse(null);
        model.addAttribute("job", job);
        
        boolean hasApplied = false;
        if (authentication != null && job != null) {
            User user = userRepository.findByUsername(authentication.getName()).orElse(null);
            if (user != null && "ROLE_STUDENT".equals(user.getRole())) {
                hasApplied = applicationRepository.existsByJobAndStudent(job, user);
            }
        }
        model.addAttribute("hasApplied", hasApplied);
        
        return "job-details";
    }
}
