package com.reviewreply.aireply.repository;

import com.reviewreply.aireply.entity.Reply;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ReplyRepository extends JpaRepository<Reply, Long> {

    Page<Reply> findByBusinessIdOrderByCreatedAtDesc(Long businessId, Pageable pageable);

    Page<Reply> findByReviewIdOrderByCreatedAtDesc(Long reviewId, Pageable pageable);
}
