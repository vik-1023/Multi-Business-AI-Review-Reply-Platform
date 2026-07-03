package com.reviewreply.notification.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.reviewreply.common.security.JwtTokenProvider;
import com.reviewreply.notification.dto.ReplyApprovalRequest;
import com.reviewreply.notification.dto.SendEmailRequest;
import com.reviewreply.notification.repository.NotificationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class NotificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private NotificationRepository notificationRepository;

    @MockBean
    private JavaMailSender mailSender;

    private String accessToken;

    @BeforeEach
    void setUp() {
        notificationRepository.deleteAll();
        doNothing().when(mailSender).send(any(SimpleMailMessage.class));
        accessToken = jwtTokenProvider.generateAccessToken("testuser", 1L, List.of("BUSINESS_ADMIN"), 1L);
    }

    @Test
    void sendEmail_requiresAuthentication() throws Exception {
        SendEmailRequest request = new SendEmailRequest();
        request.setUserId(1L);
        request.setSubject("Test Subject");
        request.setMessage("Test message");
        request.setRecipientEmail("recipient@example.com");

        mockMvc.perform(post("/api/notifications/email")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void sendEmail_createsNotification() throws Exception {
        SendEmailRequest request = new SendEmailRequest();
        request.setUserId(1L);
        request.setBusinessId(10L);
        request.setSubject("Test Subject");
        request.setMessage("Test message");
        request.setRecipientEmail("recipient@example.com");

        mockMvc.perform(post("/api/notifications/email")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.type").value("EMAIL"))
                .andExpect(jsonPath("$.data.sent").value(true));
    }

    @Test
    void sendReplyApproval_createsNotification() throws Exception {
        ReplyApprovalRequest request = new ReplyApprovalRequest();
        request.setUserId(1L);
        request.setBusinessId(10L);
        request.setRecipientEmail("manager@example.com");
        request.setBusinessName("Test Cafe");
        request.setReviewId(100L);
        request.setReviewText("Great food!");
        request.setProposedReply("Thank you for your kind words!");

        mockMvc.perform(post("/api/notifications/reply-approval")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.type").value("REPLY_APPROVAL"));
    }

    @Test
    void getNotificationHistory_returnsPaginatedResults() throws Exception {
        SendEmailRequest request = new SendEmailRequest();
        request.setUserId(1L);
        request.setSubject("History Test");
        request.setMessage("History message");
        request.setRecipientEmail("history@example.com");

        mockMvc.perform(post("/api/notifications/email")
                .header("Authorization", "Bearer " + accessToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)));

        mockMvc.perform(get("/api/notifications")
                        .header("Authorization", "Bearer " + accessToken)
                        .param("userId", "1")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content").isArray())
                .andExpect(jsonPath("$.data.totalElements").value(1));
    }
}
