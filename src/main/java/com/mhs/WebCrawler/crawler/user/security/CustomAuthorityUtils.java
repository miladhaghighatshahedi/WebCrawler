package com.mhs.WebCrawler.crawler.user.security;

import com.mhs.WebCrawler.crawler.user.security.role.UserRole;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;


import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class CustomAuthorityUtils {

    public static Set<? extends GrantedAuthority> getAuthorities(Set<UserRole> roles) {
        return roles.stream()
                .flatMap(role -> Stream.concat(
                        Stream.of(new SimpleGrantedAuthority(role.getName())),
                        role.getPermissions().stream()
                                .map(permission -> new SimpleGrantedAuthority(permission.getName()))
                )).collect(Collectors.toSet());
    }

}
