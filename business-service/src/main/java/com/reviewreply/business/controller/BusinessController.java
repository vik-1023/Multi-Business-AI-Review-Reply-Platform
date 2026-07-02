package com.reviewreply.business.controller;

import com.reviewreply.business.dto.BusinessProfileResponse;
import com.reviewreply.business.dto.BusinessRequest;
import com.reviewreply.business.dto.BusinessResponse;
import com.reviewreply.business.dto.DashboardStatsResponse;
import com.reviewreply.business.entity.Business;
import com.reviewreply.business.security.JwtUserPrincipal;
import com.reviewreply.business.service.BusinessService;
import com.reviewreply.business.service.DashboardService;
import com.reviewreply.common.dto.ApiResponse;
import com.reviewreply.common.dto.PageResponse;
import com.reviewreply.common.util.PageMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/businesses")
@Tag(name = "Businesses", description = "Business CRUD, profile, and dashboard operations")
public class BusinessController {

    private final BusinessService businessService;
    private final DashboardService dashboardService;

    public BusinessController(BusinessService businessService, DashboardService dashboardService) {
        this.businessService = businessService;
        this.dashboardService = dashboardService;
    }

    @PostMapping
    @Operation(summary = "Create a new business")
    public ResponseEntity<ApiResponse<BusinessResponse>> createBusiness(
            @Valid @RequestBody BusinessRequest request,
            @AuthenticationPrincipal JwtUserPrincipal principal) {
        BusinessResponse response = businessService.createBusiness(request, principal);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Business created successfully", response));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing business")
    public ResponseEntity<ApiResponse<BusinessResponse>> updateBusiness(
            @PathVariable Long id,
            @Valid @RequestBody BusinessRequest request,
            @AuthenticationPrincipal JwtUserPrincipal principal) {
        BusinessResponse response = businessService.updateBusiness(id, request, principal);
        return ResponseEntity.ok(ApiResponse.success("Business updated successfully", response));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a business")
    public ResponseEntity<ApiResponse<Void>> deleteBusiness(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtUserPrincipal principal) {
        businessService.deleteBusiness(id, principal);
        return ResponseEntity.ok(ApiResponse.success("Business deleted successfully", null));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get business by ID")
    public ResponseEntity<ApiResponse<BusinessResponse>> getBusinessById(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtUserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(businessService.getBusinessById(id, principal)));
    }

    @GetMapping
    @Operation(summary = "Get all businesses with pagination")
    public ResponseEntity<ApiResponse<PageResponse<BusinessResponse>>> getAllBusinesses(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal JwtUserPrincipal principal) {
        Page<Business> businesses = businessService.getBusinessesPage(
                principal, PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")));
        return ResponseEntity.ok(ApiResponse.success(
                PageMapper.toPageResponse(businesses, businessService::mapToResponse)));
    }

    @GetMapping("/{id}/profile")
    @Operation(summary = "Get business profile")
    public ResponseEntity<ApiResponse<BusinessProfileResponse>> getBusinessProfile(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtUserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(businessService.getBusinessProfile(id, principal)));
    }

    @GetMapping("/{id}/dashboard-stats")
    @Operation(summary = "Get aggregated dashboard statistics for a business")
    public ResponseEntity<ApiResponse<DashboardStatsResponse>> getDashboardStats(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtUserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(dashboardService.getDashboardStats(id, principal)));
    }
}
