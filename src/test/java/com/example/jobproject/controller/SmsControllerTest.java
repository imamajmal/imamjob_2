package com.example.jobproject.controller;

import com.example.jobproject.entity.SmsNotification;
import com.example.jobproject.service.SmsService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SmsController.class)
class SmsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SmsService smsService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testSendSms() throws Exception {
        SmsNotification sms = new SmsNotification();
        sms.setRecipientPhone("9876543210");
        sms.setMessage("Hello");
        sms.setEventType("GENERAL");
        sms.setStatus("SENT");

        Mockito.when(smsService.sendSms(anyString(), anyString(), anyString())).thenReturn(sms);

        mockMvc.perform(post("/api/sms/send")
                .param("phoneNumber", "9876543210")
                .param("message", "Hello")
                .param("eventType", "GENERAL")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.recipientPhone").value("9876543210"))
                .andExpect(jsonPath("$.status").value("SENT"));
    }

    @Test
    void testGetAllSms() throws Exception {
        List<SmsNotification> smsList = Arrays.asList(new SmsNotification(), new SmsNotification());

        Mockito.when(smsService.getAllSms()).thenReturn(smsList);

        mockMvc.perform(get("/api/sms/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void testGetSmsById() throws Exception {
        SmsNotification sms = new SmsNotification();
        sms.setId(1L);

        Mockito.when(smsService.getSmsById(1L)).thenReturn(sms);

        mockMvc.perform(get("/api/sms/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }
}

