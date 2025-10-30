package com.mhs.WebCrawler.crawler.user.security;

import com.mhs.WebCrawler.crawler.user.User;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Set;

@Getter
@AllArgsConstructor
public class CustomUserDetails implements UserDetails {

    private final String id;
    private final String username;
    private final String password;
    private final Set<? extends GrantedAuthority> authorities;
    private final boolean accountNonExpired;
    private final boolean accountNonLocked;
    private final boolean credentialsNonExpired;
    private final boolean enabled;

    public static CustomUserDetails fromUserEntity(User user){
        return new CustomUserDetails(
                user.getId(),
                user.getUsername(),
                user.getPassword(),
                CustomAuthorityUtils.getAuthorities(user.getRoles()),
                true,
                true,
                true,
                true
        );
    }

}
