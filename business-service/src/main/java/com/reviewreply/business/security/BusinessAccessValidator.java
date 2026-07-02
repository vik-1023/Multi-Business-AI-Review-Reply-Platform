package com.reviewreply.business.security;

import com.reviewreply.business.entity.Business;
import com.reviewreply.common.enums.Role;
import com.reviewreply.common.exception.UnauthorizedException;
import org.springframework.stereotype.Component;

@Component
public class BusinessAccessValidator {

    public void validateAccess(JwtUserPrincipal principal, Business business) {
        if (principal.isSuperAdmin()) {
            return;
        }

        if (principal.hasRole(Role.BUSINESS_ADMIN)
                && business.getOwnerId().equals(principal.getUserId())) {
            return;
        }

        if (principal.hasRole(Role.EMPLOYEE)
                && principal.getBusinessId() != null
                && business.getId().equals(principal.getBusinessId())) {
            return;
        }

        throw new UnauthorizedException("You do not have access to this business");
    }
}
