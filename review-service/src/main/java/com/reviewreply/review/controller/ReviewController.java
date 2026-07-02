package com.reviewreply.review.controller;

import com.reviewreply.common.dto.ApiResponse;
import com.reviewreply.common.dto.PageResponse;
import com.reviewreply.common.util.PageMapper;
import com.reviewreply.review.dto.ReviewRequest;
import com.reviewreply.review.dto.ReviewResponse;
import com.reviewreply.review.dto.ReviewStatsResponse;
import com.reviewreply.review.entity.Review;
import com.reviewreply.review.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/reviews")
@Tag(name = "Reviews", description = "Review management and analytics")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping
    @Operation(summary = "Create a new review")
    public ResponseEntity<ApiResponse<ReviewResponse>> createReview(@Valid @RequestBody ReviewRequest request) {
        ReviewResponse response = reviewService.createReview(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Review created successfully", response));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing review")
    public ResponseEntity<ApiResponse<ReviewResponse>> updateReview(
            @PathVariable Long id,
            @Valid @RequestBody ReviewRequest request) {
        ReviewResponse response = reviewService.updateReview(id, request);
        return ResponseEntity.ok(ApiResponse.success("Review updated successfully", response));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a review")
    public ResponseEntity<ApiResponse<Void>> deleteReview(@PathVariable Long id) {
        reviewService.deleteReview(id);
        return ResponseEntity.ok(ApiResponse.success("Review deleted successfully", null));
    }

    @GetMapping("/stats")
    @Operation(summary = "Get review statistics for dashboard")
    public ResponseEntity<ApiResponse<ReviewStatsResponse>> getReviewStats(
            @RequestParam Long businessId) {
        return ResponseEntity.ok(ApiResponse.success(reviewService.getReviewStats(businessId)));
    }

    @GetMapping
    @Operation(summary = "Get all reviews with pagination, sorting, search, and filters")
    public ResponseEntity<ApiResponse<PageResponse<ReviewResponse>>> getAllReviews(
            @RequestParam(required = false) Long businessId,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Integer rating,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "reviewDate,desc") String[] sort) {
        Sort.Direction direction = sort.length > 1 && "asc".equalsIgnoreCase(sort[1])
                ? Sort.Direction.ASC : Sort.Direction.DESC;
        String sortField = sort.length > 0 ? sort[0] : "reviewDate";
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(direction, sortField));

        Page<Review> reviews = reviewService.getAllReviews(businessId, search, rating, startDate, endDate, pageRequest);
        PageResponse<ReviewResponse> pageResponse = PageMapper.toPageResponse(reviews, reviewService::toResponse);
        return ResponseEntity.ok(ApiResponse.success(pageResponse));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a review by ID")
    public ResponseEntity<ApiResponse<ReviewResponse>> getReviewById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(reviewService.getReviewById(id)));
    }
}
