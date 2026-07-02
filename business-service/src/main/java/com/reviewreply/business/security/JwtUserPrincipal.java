package com.reviewreply.business.security;

import com.reviewreply.common.enums.Role;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

public class JwtUserPrincipal implements UserDetails {

    private final Long userId;
    private final String username;
    private final List<String> roles;
    private final Long businessId;

    public JwtUserPrincipal(Long userId, String username, List<String> roles, Long businessId) {
        this.userId = userId;
        this.username = username;
        this.roles = roles;
        this.businessId = businessId;
    }

    public Long getUserId() {
        return userId;
    }

    public Long getBusinessId() {
        return businessId;
    }

    public boolean hasRole(Role role) {
        return roles.contains(role.name());
    }

    public boolean isSuperAdmin() {
        return hasRole(Role.SUPER_ADMIN);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return roles.stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                .collect(Collectors.toList());
    }

    @Override
    public String getPassword() {
        return "";
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
