package com.collaborative.whiteboard.security;

import com.collaborative.whiteboard.domain.entity.User;
import com.collaborative.whiteboard.domain.entity.enums.UserRole;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * {link UserDetails} bound to our domain user. {link #getUsername()} returns email because
 * login identifies users by email (see {code LoginRequest}).
 */
@Getter
public class AccountPrincipal implements UserDetails {

    private final Long id;
    private final String email;
    private final String displayUsername;
    private final String passwordHash;
    private final UserRole role;
    private final Collection<? extends GrantedAuthority> authorities;

    public AccountPrincipal(Long id, String email, String displayUsername, String passwordHash, UserRole role) {
        this.id = id;
        this.email = email;
        this.displayUsername = displayUsername;
        this.passwordHash = passwordHash;
        this.role = role;
        this.authorities = List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    public static AccountPrincipal fromEntity(User user) {
        return new AccountPrincipal(
                user.getId(),
                user.getEmail(),
                user.getUsername(),
                user.getPasswordHash(),
                user.getRole()
        );
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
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
