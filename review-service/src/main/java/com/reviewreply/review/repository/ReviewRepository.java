package com.reviewreply.review.repository;

import com.reviewreply.review.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long>, JpaSpecificationExecutor<Review> {

    long countByBusinessId(Long businessId);

    long countByBusinessIdAndRatingBetween(Long businessId, Integer minRating, Integer maxRating);

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.businessId = :businessId")
    Double findAverageRatingByBusinessId(@Param("businessId") Long businessId);

    @Query("SELECT YEAR(r.reviewDate), MONTH(r.reviewDate), COUNT(r), AVG(r.rating) " +
           "FROM Review r WHERE r.businessId = :businessId " +
           "GROUP BY YEAR(r.reviewDate), MONTH(r.reviewDate) " +
           "ORDER BY YEAR(r.reviewDate), MONTH(r.reviewDate)")
    List<Object[]> findMonthlyTrendsByBusinessId(@Param("businessId") Long businessId);
}
