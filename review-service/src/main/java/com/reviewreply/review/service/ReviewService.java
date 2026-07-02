package com.reviewreply.review.service;

import com.reviewreply.common.exception.ResourceNotFoundException;
import com.reviewreply.review.dto.*;
import com.reviewreply.review.entity.Review;
import com.reviewreply.review.repository.ReviewRepository;
import com.reviewreply.review.repository.ReviewSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class ReviewService {

    private final ReviewRepository reviewRepository;

    public ReviewService(ReviewRepository reviewRepository) {
        this.reviewRepository = reviewRepository;
    }

    public ReviewResponse createReview(ReviewRequest request) {
        Review review = new Review();
        applyRequestToEntity(request, review);
        return toResponse(reviewRepository.save(review));
    }

    public ReviewResponse updateReview(Long id, ReviewRequest request) {
        Review review = findReviewOrThrow(id);
        applyRequestToEntity(request, review);
        return toResponse(reviewRepository.save(review));
    }

    public void deleteReview(Long id) {
        Review review = findReviewOrThrow(id);
        reviewRepository.delete(review);
    }

    @Transactional(readOnly = true)
    public ReviewResponse getReviewById(Long id) {
        return toResponse(findReviewOrThrow(id));
    }

    @Transactional(readOnly = true)
    public Page<Review> getAllReviews(Long businessId,
                                      String search,
                                      Integer rating,
                                      LocalDate startDate,
                                      LocalDate endDate,
                                      Pageable pageable) {
        Specification<Review> spec = ReviewSpecification.withFilters(businessId, search, rating, startDate, endDate);
        return reviewRepository.findAll(spec, pageable);
    }

    @Transactional(readOnly = true)
    public ReviewStatsResponse getReviewStats(Long businessId) {
        ReviewStatsResponse stats = new ReviewStatsResponse();
        stats.setTotalReviews(reviewRepository.countByBusinessId(businessId));
        stats.setPositiveReviews(reviewRepository.countByBusinessIdAndRatingBetween(businessId, 4, 5));
        stats.setNegativeReviews(reviewRepository.countByBusinessIdAndRatingBetween(businessId, 1, 2));

        Double averageRating = reviewRepository.findAverageRatingByBusinessId(businessId);
        stats.setAverageRating(averageRating != null ? Math.round(averageRating * 100.0) / 100.0 : 0.0);

        List<MonthlyTrend> trends = new ArrayList<>();
        for (Object[] row : reviewRepository.findMonthlyTrendsByBusinessId(businessId)) {
            int year = ((Number) row[0]).intValue();
            int month = ((Number) row[1]).intValue();
            long count = ((Number) row[2]).longValue();
            double avg = row[3] != null ? ((Number) row[3]).doubleValue() : 0.0;
            trends.add(new MonthlyTrend(String.format("%04d-%02d", year, month), count,
                    Math.round(avg * 100.0) / 100.0));
        }
        stats.setMonthlyTrends(trends);
        return stats;
    }

    public ReviewResponse toResponse(Review review) {
        ReviewResponse response = new ReviewResponse();
        response.setId(review.getId());
        response.setBusinessId(review.getBusinessId());
        response.setCustomerName(review.getCustomerName());
        response.setCustomerEmail(review.getCustomerEmail());
        response.setRating(review.getRating());
        response.setReviewText(review.getReviewText());
        response.setSource(review.getSource());
        response.setReviewDate(review.getReviewDate());
        response.setCreatedAt(review.getCreatedAt());
        response.setUpdatedAt(review.getUpdatedAt());
        return response;
    }

    private Review findReviewOrThrow(Long id) {
        return reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found with id: " + id));
    }

    private void applyRequestToEntity(ReviewRequest request, Review review) {
        review.setBusinessId(request.getBusinessId());
        review.setCustomerName(request.getCustomerName());
        review.setCustomerEmail(request.getCustomerEmail());
        review.setRating(request.getRating());
        review.setReviewText(request.getReviewText());
        review.setSource(request.getSource());
        review.setReviewDate(request.getReviewDate());
    }
}
