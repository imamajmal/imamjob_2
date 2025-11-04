package com.example.jobproject.controller;

import com.example.jobproject.entity.Job;
import com.example.jobproject.service.JobService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(JobController.class)
class JobControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private JobService jobService;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private Authentication authentication;

    @Test
    void testAddJob() throws Exception {
        Job job = new Job();
        job.setTitle("Java Developer");

        Mockito.when(authentication.getName()).thenReturn("employer@gmail.com");
        Mockito.when(jobService.addJob(any(Job.class), eq("employer@gmail.com"))).thenReturn(job);

        mockMvc.perform(post("/api/jobs/add")
                .principal(authentication)  // simulate logged-in user
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(job)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Java Developer"));
    }

    @Test
    void testUpdateJob() throws Exception {
        Job job = new Job();
        job.setTitle("Updated Job");

        Mockito.when(authentication.getName()).thenReturn("employer@gmail.com");
        Mockito.when(jobService.updateJob(eq(1L), any(Job.class), eq("employer@gmail.com"))).thenReturn(job);

        mockMvc.perform(put("/api/jobs/update/1")
                .principal(authentication)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(job)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Job"));
    }

    @Test
    void testDeleteJob() throws Exception {
        Mockito.when(authentication.getName()).thenReturn("employer@gmail.com");

        mockMvc.perform(delete("/api/jobs/delete/1").principal(authentication))
                .andExpect(status().isOk())
                .andExpect(content().string("Job deleted successfully"));
    }

    @Test
    void testGetAllJobs() throws Exception {
        List<Job> jobs = Arrays.asList(new Job(), new Job());
        Mockito.when(jobService.getAllJobs()).thenReturn(jobs);

        mockMvc.perform(get("/api/jobs/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void testGetEmployerJobs() throws Exception {
        List<Job> jobs = Arrays.asList(new Job(), new Job());

        Mockito.when(authentication.getName()).thenReturn("employer@gmail.com");
        Mockito.when(jobService.getEmployerJobs("employer@gmail.com")).thenReturn(jobs);

        mockMvc.perform(get("/api/jobs/my-jobs").principal(authentication))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }
}
