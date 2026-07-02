package com.reviewreply.business.service;

import com.reviewreply.business.dto.BusinessProfileResponse;
import com.reviewreply.business.dto.BusinessRequest;
import com.reviewreply.business.dto.BusinessResponse;
import com.reviewreply.business.entity.Business;
import com.reviewreply.business.repository.BusinessRepository;
import com.reviewreply.business.security.BusinessAccessValidator;
import com.reviewreply.business.security.JwtUserPrincipal;
import com.reviewreply.common.enums.Role;
import com.reviewreply.common.exception.ResourceNotFoundException;
import com.reviewreply.common.exception.UnauthorizedException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

@Service
public class BusinessService {

    private final BusinessRepository businessRepository;
    private final BusinessAccessValidator businessAccessValidator;

    public BusinessService(BusinessRepository businessRepository,
                           BusinessAccessValidator businessAccessValidator) {
        this.businessRepository = businessRepository;
        this.businessAccessValidator = businessAccessValidator;
    }

    @Transactional
    public BusinessResponse createBusiness(BusinessRequest request, JwtUserPrincipal principal) {
        if (!principal.isSuperAdmin() && !principal.hasRole(Role.BUSINESS_ADMIN)) {
            throw new UnauthorizedException("Only SUPER_ADMIN or BUSINESS_ADMIN can create businesses");
        }

        Business business = new Business();
        applyRequestToEntity(request, business);
        business.setOwnerId(principal.getUserId());
        business = businessRepository.save(business);
        return mapToResponse(business);
    }

    @Transactional
    public BusinessResponse updateBusiness(Long id, BusinessRequest request, JwtUserPrincipal principal) {
        Business business = findBusinessOrThrow(id);
        businessAccessValidator.validateAccess(principal, business);
        applyRequestToEntity(request, business);
        business = businessRepository.save(business);
        return mapToResponse(business);
    }

    @Transactional
    public void deleteBusiness(Long id, JwtUserPrincipal principal) {
        Business business = findBusinessOrThrow(id);
        businessAccessValidator.validateAccess(principal, business);

        if (!principal.isSuperAdmin() && !principal.hasRole(Role.BUSINESS_ADMIN)) {
            throw new UnauthorizedException("Only SUPER_ADMIN or BUSINESS_ADMIN can delete businesses");
        }

        businessRepository.delete(business);
    }

    public BusinessResponse getBusinessById(Long id, JwtUserPrincipal principal) {
        Business business = findBusinessOrThrow(id);
        businessAccessValidator.validateAccess(principal, business);
        return mapToResponse(business);
    }

    public Page<Business> getBusinessesPage(JwtUserPrincipal principal, Pageable pageable) {
        if (principal.isSuperAdmin()) {
            return businessRepository.findAll(pageable);
        }

        if (principal.hasRole(Role.BUSINESS_ADMIN)) {
            return businessRepository.findByOwnerId(principal.getUserId(), pageable);
        }

        if (principal.hasRole(Role.EMPLOYEE)) {
            Long businessId = principal.getBusinessId();
            if (businessId == null) {
                return new PageImpl<>(Collections.emptyList(), pageable, 0);
            }
            return businessRepository.findById(businessId)
                    .map(business -> new PageImpl<>(List.of(business), pageable, 1))
                    .orElse(new PageImpl<>(Collections.emptyList(), pageable, 0));
        }

        return new PageImpl<>(Collections.emptyList(), pageable, 0);
    }

    public BusinessProfileResponse getBusinessProfile(Long id, JwtUserPrincipal principal) {
        Business business = findBusinessOrThrow(id);
        businessAccessValidator.validateAccess(principal, business);
        return mapToProfileResponse(business);
    }

    public Business findBusinessOrThrow(Long id) {
        return businessRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Business not found with id: " + id));
    }

    private void applyRequestToEntity(BusinessRequest request, Business business) {
        business.setBusinessName(request.getBusinessName());
        business.setIndustryType(request.getIndustryType());
        business.setWebsite(request.getWebsite());
        business.setEmail(request.getEmail());
        business.setPhoneNumber(request.getPhoneNumber());
        business.setAddress(request.getAddress());
        business.setCountry(request.getCountry());
        business.setLanguage(request.getLanguage());
        business.setBrandTone(request.getBrandTone());
        business.setAiInstructions(request.getAiInstructions());
        business.setAutoReplyEnabled(request.isAutoReplyEnabled());
    }

    public BusinessResponse mapToResponse(Business business) {
        BusinessResponse response = new BusinessResponse();
        response.setId(business.getId());
        response.setBusinessName(business.getBusinessName());
        response.setIndustryType(business.getIndustryType());
        response.setWebsite(business.getWebsite());
        response.setEmail(business.getEmail());
        response.setPhoneNumber(business.getPhoneNumber());
        response.setAddress(business.getAddress());
        response.setCountry(business.getCountry());
        response.setLanguage(business.getLanguage());
        response.setBrandTone(business.getBrandTone());
        response.setAiInstructions(business.getAiInstructions());
        response.setAutoReplyEnabled(business.isAutoReplyEnabled());
        response.setOwnerId(business.getOwnerId());
        response.setCreatedAt(business.getCreatedAt());
        response.setUpdatedAt(business.getUpdatedAt());
        return response;
    }

    private BusinessProfileResponse mapToProfileResponse(Business business) {
        BusinessProfileResponse response = new BusinessProfileResponse();
        response.setId(business.getId());
        response.setBusinessName(business.getBusinessName());
        response.setIndustryType(business.getIndustryType());
        response.setWebsite(business.getWebsite());
        response.setEmail(business.getEmail());
        response.setPhoneNumber(business.getPhoneNumber());
        response.setAddress(business.getAddress());
        response.setCountry(business.getCountry());
        response.setLanguage(business.getLanguage());
        response.setBrandTone(business.getBrandTone());
        response.setAutoReplyEnabled(business.isAutoReplyEnabled());
        response.setOwnerId(business.getOwnerId());
        response.setCreatedAt(business.getCreatedAt());
        response.setUpdatedAt(business.getUpdatedAt());
        return response;
    }
}
