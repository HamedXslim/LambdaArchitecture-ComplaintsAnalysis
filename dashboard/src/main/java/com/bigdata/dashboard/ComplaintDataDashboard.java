package com.bigdata.dashboard;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.cassandra.repository.config.EnableCassandraRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;



@SpringBootApplication
@EnableScheduling
@EnableCassandraRepositories("com.bigdata.dashboard.repository")
public class ComplaintDataDashboard  {
    public static void main(String[] args) {
        System.out.println("Starting Complaint Dashboard...");
        SpringApplication.run(ComplaintDataDashboard.class, args);
    }
}

