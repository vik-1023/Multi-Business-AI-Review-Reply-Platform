package com.reviewreply.business.security;

import com.reviewreply.common.security.JwtTokenProvider;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class JwtUserDetailsService {

    private final JwtTokenProvider jwtTokenProvider;
    private final JwtBusinessIdExtractor jwtBusinessIdExtractor;

    public JwtUserDetailsService(JwtTokenProvider jwtTokenProvider,
                                 JwtBusinessIdExtractor jwtBusinessIdExtractor) {
        this.jwtTokenProvider = jwtTokenProvider;
        this.jwtBusinessIdExtractor = jwtBusinessIdExtractor;
    }

    public JwtUserPrincipal loadUserFromToken(String token) {
        String username = jwtTokenProvider.extractUsername(token);
        Long userId = jwtTokenProvider.extractUserId(token);
        List<String> roles = jwtTokenProvider.extractRoles(token);
        Long businessId = jwtBusinessIdExtractor.extractBusinessId(token);
        return new JwtUserPrincipal(userId, username, roles, businessId);
    }
}
