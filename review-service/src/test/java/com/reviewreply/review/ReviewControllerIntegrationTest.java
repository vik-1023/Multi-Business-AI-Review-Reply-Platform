package com.reviewreply.review;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.reviewreply.common.enums.ReviewSource;
import com.reviewreply.common.security.JwtTokenProvider;
import com.reviewreply.review.dto.ReviewRequest;
import com.reviewreply.review.entity.Review;
import com.reviewreply.review.repository.ReviewRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ReviewControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    private String accessToken;
    private static final Long BUSINESS_ID = 1L;

    @BeforeEach
    void setUp() {
        reviewRepository.deleteAll();
        accessToken = jwtTokenProvider.generateAccessToken("testuser", 1L, List.of("BUSINESS_ADMIN"), 1L);
    }

    @Test
    void createReview_shouldReturnCreated() throws Exception {
        ReviewRequest request = buildReviewRequest("Alice", 5, "Great service!");

        mockMvc.perform(post("/api/reviews")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.customerName").value("Alice"))
                .andExpect(jsonPath("$.data.rating").value(5));
    }

    @Test
    void getReviewById_shouldReturnReview() throws Exception {
        Review saved = saveReview("Bob", 4, "Good experience");

        mockMvc.perform(get("/api/reviews/" + saved.getId())
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(saved.getId()))
                .andExpect(jsonPath("$.data.customerName").value("Bob"));
    }

    @Test
    void updateReview_shouldReturnUpdatedReview() throws Exception {
        Review saved = saveReview("Carol", 3, "Average");
        ReviewRequest update = buildReviewRequest("Carol Updated", 4, "Better now");

        mockMvc.perform(put("/api/reviews/" + saved.getId())
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(update)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.customerName").value("Carol Updated"))
                .andExpect(jsonPath("$.data.rating").value(4));
    }

    @Test
    void deleteReview_shouldRemoveReview() throws Exception {
        Review saved = saveReview("Dave", 2, "Poor service");

        mockMvc.perform(delete("/api/reviews/" + saved.getId())
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        mockMvc.perform(get("/api/reviews/" + saved.getId())
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void getAllReviews_shouldSupportPaginationSearchAndFilters() throws Exception {
        saveReview("Emma Wilson", 5, "Excellent food");
        saveReview("Frank Lee", 2, "Long wait time");
        saveReview("Emma Stone", 4, "Nice ambiance");

        mockMvc.perform(get("/api/reviews")
                        .header("Authorization", "Bearer " + accessToken)
                        .param("businessId", BUSINESS_ID.toString())
                        .param("search", "emma")
                        .param("rating", "5")
                        .param("page", "0")
                        .param("size", "10")
                        .param("sort", "reviewDate,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(1)))
                .andExpect(jsonPath("$.data.content[0].customerName").value("Emma Wilson"));
    }

    @Test
    void getAllReviews_shouldFilterByDateRange() throws Exception {
        Review review = saveReview("Grace", 3, "Okay");
        review.setReviewDate(LocalDate.of(2025, 1, 15));
        reviewRepository.save(review);

        mockMvc.perform(get("/api/reviews")
                        .header("Authorization", "Bearer " + accessToken)
                        .param("businessId", BUSINESS_ID.toString())
                        .param("startDate", "2025-01-01")
                        .param("endDate", "2025-01-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(1)));
    }

    @Test
    void getReviewStats_shouldReturnDashboardMetrics() throws Exception {
        saveReview("Positive One", 5, "Amazing");
        saveReview("Positive Two", 4, "Good");
        saveReview("Negative One", 1, "Bad");
        saveReview("Neutral", 3, "Fine");

        mockMvc.perform(get("/api/reviews/stats")
                        .header("Authorization", "Bearer " + accessToken)
                        .param("businessId", BUSINESS_ID.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalReviews").value(4))
                .andExpect(jsonPath("$.data.positiveReviews").value(2))
                .andExpect(jsonPath("$.data.negativeReviews").value(1))
                .andExpect(jsonPath("$.data.averageRating").value(3.25))
                .andExpect(jsonPath("$.data.monthlyTrends", not(empty())));
    }

    @Test
    void unauthorizedRequest_shouldReturn401() throws Exception {
        mockMvc.perform(get("/api/reviews"))
                .andExpect(status().isUnauthorized());
    }

    private ReviewRequest buildReviewRequest(String name, int rating, String text) {
        ReviewRequest request = new ReviewRequest();
        request.setBusinessId(BUSINESS_ID);
        request.setCustomerName(name);
        request.setCustomerEmail(name.toLowerCase().replace(" ", ".") + "@example.com");
        request.setRating(rating);
        request.setReviewText(text);
        request.setSource(ReviewSource.GOOGLE_REVIEWS);
        request.setReviewDate(LocalDate.now());
        return request;
    }

    private Review saveReview(String name, int rating, String text) {
        Review review = new Review();
        review.setBusinessId(BUSINESS_ID);
        review.setCustomerName(name);
        review.setCustomerEmail(name.toLowerCase().replace(" ", ".") + "@example.com");
        review.setRating(rating);
        review.setReviewText(text);
        review.setSource(ReviewSource.GOOGLE_REVIEWS);
        review.setReviewDate(LocalDate.now());
        return reviewRepository.save(review);
    }
}
