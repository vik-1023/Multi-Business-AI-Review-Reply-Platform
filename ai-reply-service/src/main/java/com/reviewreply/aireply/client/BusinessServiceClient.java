package com.reviewreply.aireply.client;

import com.reviewreply.aireply.client.dto.BusinessDetailsDto;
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
public class BusinessServiceClient {

    private final RestTemplate restTemplate;
    private final String baseUrl;

    public BusinessServiceClient(RestTemplate restTemplate,
                                 @Value("${services.business-service.base-url}") String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
    }

    public BusinessDetailsDto getBusinessById(Long businessId) {
        String url = baseUrl + "/api/businesses/" + businessId;
        try {
            ResponseEntity<ApiResponse<BusinessDetailsDto>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<ApiResponse<BusinessDetailsDto>>() {
                    }
            );
            ApiResponse<BusinessDetailsDto> body = response.getBody();
            if (body == null || !body.isSuccess() || body.getData() == null) {
                throw new ResourceNotFoundException("Business not found with id: " + businessId);
            }
            return body.getData();
        } catch (RestClientException ex) {
            throw new BusinessException("Failed to fetch business details: " + ex.getMessage());
        }
    }
}
