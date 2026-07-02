package com.reviewreply.aireply.client;

import com.reviewreply.aireply.client.dto.ReviewDetailsDto;
import com.reviewreply.common.dto.ApiResponse;
import com.reviewreply.common.exception.BusinessException;
import com.reviewreply.common.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Component
public class ReviewServiceClient {

    private final RestTemplate restTemplate;
    private final String baseUrl;

    public ReviewServiceClient(RestTemplate restTemplate,
                               @Value("${services.review-service.base-url}") String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
    }

    public ReviewDetailsDto getReviewById(Long reviewId) {
        String url = baseUrl + "/api/reviews/" + reviewId;
        try {
            ResponseEntity<ApiResponse<ReviewDetailsDto>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<ApiResponse<ReviewDetailsDto>>() {
                    }
            );
            ApiResponse<ReviewDetailsDto> body = response.getBody();
            if (body == null || !body.isSuccess() || body.getData() == null) {
                throw new ResourceNotFoundException("Review not found with id: " + reviewId);
            }
            return body.getData();
        } catch (RestClientException ex) {
            throw new BusinessException("Failed to fetch review details: " + ex.getMessage());
        }
    }
}
