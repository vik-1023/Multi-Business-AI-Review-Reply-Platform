package com.reviewreply.business.repository;

import com.reviewreply.business.entity.Business;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BusinessRepository extends JpaRepository<Business, Long> {

    Page<Business> findByOwnerId(Long ownerId, Pageable pageable);
}
