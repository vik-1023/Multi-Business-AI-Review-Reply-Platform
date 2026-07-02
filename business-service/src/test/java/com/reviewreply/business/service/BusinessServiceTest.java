package com.reviewreply.business.service;

import com.reviewreply.business.dto.BusinessRequest;
import com.reviewreply.business.dto.BusinessResponse;
import com.reviewreply.business.entity.Business;
import com.reviewreply.business.repository.BusinessRepository;
import com.reviewreply.business.security.BusinessAccessValidator;
import com.reviewreply.business.security.JwtUserPrincipal;
import com.reviewreply.common.enums.BrandTone;
import com.reviewreply.common.enums.IndustryType;
import com.reviewreply.common.enums.Role;
import com.reviewreply.common.exception.ResourceNotFoundException;
import com.reviewreply.common.exception.UnauthorizedException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BusinessServiceTest {

    @Mock
    private BusinessRepository businessRepository;

    @Mock
    private BusinessAccessValidator businessAccessValidator;

    @InjectMocks
    private BusinessService businessService;

    private Business business;
    private BusinessRequest businessRequest;
    private JwtUserPrincipal superAdmin;
    private JwtUserPrincipal businessAdmin;
    private JwtUserPrincipal employee;

    @BeforeEach
    void setUp() {
        business = new Business();
        business.setId(1L);
        business.setBusinessName("Test Restaurant");
        business.setIndustryType(IndustryType.RESTAURANT);
        business.setWebsite("https://test.com");
        business.setEmail("test@test.com");
        business.setPhoneNumber("+1234567890");
        business.setAddress("123 Main St");
        business.setCountry("US");
        business.setLanguage("en");
        business.setBrandTone(BrandTone.FRIENDLY);
        business.setAiInstructions("Be polite");
        business.setAutoReplyEnabled(true);
        business.setOwnerId(2L);
        business.setCreatedAt(LocalDateTime.now());
        business.setUpdatedAt(LocalDateTime.now());

        businessRequest = new BusinessRequest();
        businessRequest.setBusinessName("Test Restaurant");
        businessRequest.setIndustryType(IndustryType.RESTAURANT);
        businessRequest.setWebsite("https://test.com");
        businessRequest.setEmail("test@test.com");
        businessRequest.setPhoneNumber("+1234567890");
        businessRequest.setAddress("123 Main St");
        businessRequest.setCountry("US");
        businessRequest.setLanguage("en");
        businessRequest.setBrandTone(BrandTone.FRIENDLY);
        businessRequest.setAiInstructions("Be polite");
        businessRequest.setAutoReplyEnabled(true);

        superAdmin = new JwtUserPrincipal(1L, "admin", List.of(Role.SUPER_ADMIN.name()), null);
        businessAdmin = new JwtUserPrincipal(2L, "owner", List.of(Role.BUSINESS_ADMIN.name()), null);
        employee = new JwtUserPrincipal(3L, "employee", List.of(Role.EMPLOYEE.name()), 1L);
    }

    @Test
    void createBusiness_shouldSetOwnerIdAndReturnResponse() {
        when(businessRepository.save(any(Business.class))).thenAnswer(invocation -> {
            Business saved = invocation.getArgument(0);
            saved.setId(1L);
            saved.setCreatedAt(LocalDateTime.now());
            saved.setUpdatedAt(LocalDateTime.now());
            return saved;
        });

        BusinessResponse response = businessService.createBusiness(businessRequest, businessAdmin);

        assertNotNull(response);
        assertEquals("Test Restaurant", response.getBusinessName());
        assertEquals(2L, response.getOwnerId());
        verify(businessRepository).save(any(Business.class));
    }

    @Test
    void createBusiness_shouldThrowWhenEmployeeTriesToCreate() {
        assertThrows(UnauthorizedException.class,
                () -> businessService.createBusiness(businessRequest, employee));
        verify(businessRepository, never()).save(any(Business.class));
    }

    @Test
    void getBusinessById_shouldReturnBusinessWhenAccessAllowed() {
        when(businessRepository.findById(1L)).thenReturn(Optional.of(business));

        BusinessResponse response = businessService.getBusinessById(1L, superAdmin);

        assertEquals(1L, response.getId());
        assertEquals("Test Restaurant", response.getBusinessName());
        verify(businessAccessValidator).validateAccess(superAdmin, business);
    }

    @Test
    void getBusinessById_shouldThrowWhenNotFound() {
        when(businessRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> businessService.getBusinessById(99L, superAdmin));
    }

    @Test
    void updateBusiness_shouldUpdateAndReturnResponse() {
        when(businessRepository.findById(1L)).thenReturn(Optional.of(business));
        when(businessRepository.save(any(Business.class))).thenReturn(business);

        businessRequest.setBusinessName("Updated Restaurant");
        BusinessResponse response = businessService.updateBusiness(1L, businessRequest, businessAdmin);

        assertEquals("Updated Restaurant", response.getBusinessName());
        verify(businessAccessValidator).validateAccess(businessAdmin, business);
    }

    @Test
    void deleteBusiness_shouldThrowWhenEmployeeTriesToDelete() {
        when(businessRepository.findById(1L)).thenReturn(Optional.of(business));

        assertThrows(UnauthorizedException.class,
                () -> businessService.deleteBusiness(1L, employee));
        verify(businessRepository, never()).delete(any(Business.class));
    }

    @Test
    void deleteBusiness_shouldDeleteWhenBusinessAdmin() {
        when(businessRepository.findById(1L)).thenReturn(Optional.of(business));

        businessService.deleteBusiness(1L, businessAdmin);

        verify(businessAccessValidator).validateAccess(businessAdmin, business);
        verify(businessRepository).delete(business);
    }

    @Test
    void getBusinessesPage_shouldReturnAllForSuperAdmin() {
        Pageable pageable = PageRequest.of(0, 20);
        Page<Business> page = new PageImpl<>(List.of(business));
        when(businessRepository.findAll(pageable)).thenReturn(page);

        Page<Business> result = businessService.getBusinessesPage(superAdmin, pageable);

        assertEquals(1, result.getTotalElements());
        verify(businessRepository).findAll(pageable);
    }

    @Test
    void getBusinessesPage_shouldFilterByOwnerForBusinessAdmin() {
        Pageable pageable = PageRequest.of(0, 20);
        Page<Business> page = new PageImpl<>(List.of(business));
        when(businessRepository.findByOwnerId(2L, pageable)).thenReturn(page);

        Page<Business> result = businessService.getBusinessesPage(businessAdmin, pageable);

        assertEquals(1, result.getTotalElements());
        verify(businessRepository).findByOwnerId(2L, pageable);
    }

    @Test
    void getBusinessesPage_shouldReturnSingleBusinessForEmployee() {
        Pageable pageable = PageRequest.of(0, 20);
        when(businessRepository.findById(1L)).thenReturn(Optional.of(business));

        Page<Business> result = businessService.getBusinessesPage(employee, pageable);

        assertEquals(1, result.getTotalElements());
        verify(businessRepository).findById(1L);
    }

    @Test
    void getBusinessById_shouldThrowWhenAccessDenied() {
        when(businessRepository.findById(1L)).thenReturn(Optional.of(business));
        doThrow(new UnauthorizedException("Access denied"))
                .when(businessAccessValidator).validateAccess(employee, business);

        assertThrows(UnauthorizedException.class,
                () -> businessService.getBusinessById(1L, employee));
    }
}
