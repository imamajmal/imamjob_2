package com.example.jobproject.service.impl;

import com.example.jobproject.entity.Job;
import com.example.jobproject.entity.User;
import com.example.jobproject.repository.JobRepository;
import com.example.jobproject.repository.UserRepository;
import com.example.jobproject.service.impl.JobServiceImpl;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Optional;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JobServiceImplTest {

    @Mock
    private JobRepository jobRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private JobServiceImpl jobService;

    @Test
    void testAddJob_Success() {
        Job job = new Job();
        User employer = new User();
        employer.setEmail("test@gmail.com");

        when(userRepository.findByEmail("test@gmail.com")).thenReturn(Optional.of(employer));
        when(jobRepository.save(job)).thenReturn(job);

        Job result = jobService.addJob(job, "test@gmail.com");

        assertEquals(employer, job.getEmployer());
        verify(jobRepository, times(1)).save(job);
    }

    @Test
    void testAddJob_EmployerNotFound() {
        when(userRepository.findByEmail("abc@gmail.com")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> {
            jobService.addJob(new Job(), "abc@gmail.com");
        });
    }

    @Test
    void testUpdateJob_Success() {
        Job oldJob = new Job();
        User employer = new User();
        employer.setEmail("test@gmail.com");
        oldJob.setEmployer(employer);

        Job updatedJob = new Job();
        updatedJob.setTitle("New Title");

        when(jobRepository.findById(1L)).thenReturn(Optional.of(oldJob));
        when(jobRepository.save(oldJob)).thenReturn(oldJob);

        Job result = jobService.updateJob(1L, updatedJob, "test@gmail.com");

        assertEquals("New Title", result.getTitle());
        verify(jobRepository).save(oldJob);
    }

    @Test
    void testUpdateJob_Unauthorized() {
        Job oldJob = new Job();
        User employer = new User();
        employer.setEmail("owner@gmail.com");
        oldJob.setEmployer(employer);

        when(jobRepository.findById(1L)).thenReturn(Optional.of(oldJob));

        assertThrows(RuntimeException.class, () -> {
            jobService.updateJob(1L, new Job(), "other@gmail.com");
        });
    }

    @Test
    void testDeleteJob_Success() {
        Job job = new Job();
        User employer = new User();
        employer.setEmail("test@gmail.com");
        job.setEmployer(employer);

        when(jobRepository.findById(1L)).thenReturn(Optional.of(job));

        jobService.deleteJob(1L, "test@gmail.com");

        verify(jobRepository, times(1)).delete(job);
    }

    @Test
    void testGetAllJobs() {
        List<Job> jobs = Arrays.asList(new Job(), new Job());
        when(jobRepository.findAll()).thenReturn(jobs);

        List<Job> result = jobService.getAllJobs();

        assertEquals(2, result.size());
    }

    @Test
    void testGetEmployerJobs() {
        User employer = new User();
        employer.setEmail("test@gmail.com");

        List<Job> jobs = Arrays.asList(new Job(), new Job());

        when(userRepository.findByEmail("test@gmail.com")).thenReturn(Optional.of(employer));
        when(jobRepository.findByEmployer(employer)).thenReturn(jobs);

        List<Job> result = jobService.getEmployerJobs("test@gmail.com");

        assertEquals(2, result.size());
    }
}

