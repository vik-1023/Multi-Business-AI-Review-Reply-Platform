package com.reviewreply.business.service;

import com.reviewreply.business.dto.AiReplyStatsDto;
import com.reviewreply.business.dto.DashboardStatsResponse;
import com.reviewreply.business.dto.ReviewStatsDto;
import com.reviewreply.business.entity.Business;
import com.reviewreply.business.security.BusinessAccessValidator;
import com.reviewreply.business.security.JwtUserPrincipal;
import com.reviewreply.common.dto.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Service
public class DashboardService {

    private static final Logger log = LoggerFactory.getLogger(DashboardService.class);

    private final BusinessService businessService;
    private final BusinessAccessValidator businessAccessValidator;
    private final RestTemplate restTemplate;
    private final String reviewServiceUrl;
    private final String aiReplyServiceUrl;

    public DashboardService(BusinessService businessService,
                            BusinessAccessValidator businessAccessValidator,
                            RestTemplate restTemplate,
                            @Value("${services.review-service.url}") String reviewServiceUrl,
                            @Value("${services.ai-reply-service.url}") String aiReplyServiceUrl) {
        this.businessService = businessService;
        this.businessAccessValidator = businessAccessValidator;
        this.restTemplate = restTemplate;
        this.reviewServiceUrl = reviewServiceUrl;
        this.aiReplyServiceUrl = aiReplyServiceUrl;
    }

    public DashboardStatsResponse getDashboardStats(Long businessId, JwtUserPrincipal principal) {
        Business business = businessService.findBusinessOrThrow(businessId);
        businessAccessValidator.validateAccess(principal, business);

        ReviewStatsDto reviewStats = fetchReviewStats(businessId);
        AiReplyStatsDto aiReplyStats = fetchAiReplyStats(businessId);

        DashboardStatsResponse response = new DashboardStatsResponse();
        response.setBusinessId(business.getId());
        response.setBusinessName(business.getBusinessName());
        response.setReviewStats(reviewStats);
        response.setAiReplyStats(aiReplyStats);
        return response;
    }

    private ReviewStatsDto fetchReviewStats(Long businessId) {
        try {
            String url = reviewServiceUrl + "/api/reviews/stats?businessId=" + businessId;
            ApiResponse<ReviewStatsDto> apiResponse = restTemplate.exchange(
                    url,
                    org.springframework.http.HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<ApiResponse<ReviewStatsDto>>() {
                    }
            ).getBody();

            if (apiResponse != null && apiResponse.getData() != null) {
                return apiResponse.getData();
            }
        } catch (RestClientException ex) {
            log.warn("Failed to fetch review stats for business {}: {}", businessId, ex.getMessage());
        }
        return emptyReviewStats();
    }

    private AiReplyStatsDto fetchAiReplyStats(Long businessId) {
        try {
            String url = aiReplyServiceUrl + "/api/replies/stats";
            ApiResponse<AiReplyStatsDto> apiResponse = restTemplate.exchange(
                    url,
                    org.springframework.http.HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<ApiResponse<AiReplyStatsDto>>() {
                    }
            ).getBody();

            if (apiResponse != null && apiResponse.getData() != null) {
                return apiResponse.getData();
            }
        } catch (RestClientException ex) {
            log.warn("Failed to fetch AI reply stats for business {}: {}", businessId, ex.getMessage());
        }
        return emptyAiReplyStats();
    }

    private ReviewStatsDto emptyReviewStats() {
        ReviewStatsDto stats = new ReviewStatsDto();
        stats.setTotalReviews(0);
        stats.setPendingReviews(0);
        stats.setRepliedReviews(0);
        stats.setAverageRating(0.0);
        return stats;
    }

    private AiReplyStatsDto emptyAiReplyStats() {
        AiReplyStatsDto stats = new AiReplyStatsDto();
        stats.setTotalRepliesGenerated(0);
        stats.setApprovedReplies(0);
        stats.setPendingApproval(0);
        stats.setRejectedReplies(0);
        return stats;
    }
}
