package com.example.jobproject.service.impl;

import com.example.jobproject.entity.SmsNotification;
import com.example.jobproject.repository.SmsNotificationRepository;
import com.example.jobproject.service.impl.SmsServiceImpl;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SmsServiceImplTest {

    @Mock
    private SmsNotificationRepository smsRepository;

    @InjectMocks
    private SmsServiceImpl smsService;

    @Test
    void testSendSms() {
        SmsNotification savedSms = SmsNotification.builder()
                .recipientPhone("9876543210")
                .message("Hello")
                .eventType("GENERAL")
                .status("SENT")
                .build();

        when(smsRepository.save(any(SmsNotification.class))).thenReturn(savedSms);

        SmsNotification result = smsService.sendSms("9876543210", "Hello", "GENERAL");

        assertEquals("9876543210", result.getRecipientPhone());
        assertEquals("Hello", result.getMessage());
        assertEquals("SENT", result.getStatus());
    }

    @Test
    void testGetAllSms() {
        List<SmsNotification> list = Arrays.asList(new SmsNotification(), new SmsNotification());
        when(smsRepository.findAll()).thenReturn(list);

        List<SmsNotification> result = smsService.getAllSms();

        assertEquals(2, result.size());
    }

    @Test
    void testGetSmsById_Success() {
        SmsNotification sms = new SmsNotification();
        sms.setId(1L);

        when(smsRepository.findById(1L)).thenReturn(Optional.of(sms));

        SmsNotification result = smsService.getSmsById(1L);

        assertEquals(1L, result.getId());
    }

    @Test
    void testGetSmsById_NotFound() {
        when(smsRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> {
            smsService.getSmsById(1L);
        });
    }
}
