package com.project.jobscheduler;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class JobschedulerApplication {
    public static void main(String[] args) {
        SpringApplication.run(JobschedulerApplication.class, args);
        System.out.println("\n🚀 Job Scheduler Application Started!");
        System.out.println("📊 Open: http://localhost:8080");
        System.out.println("📚 Base Paper: Kumar et al. (2023) - Journal of Intelligent Manufacturing\n");
    }
}