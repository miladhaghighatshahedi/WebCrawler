package com.mhs.WebCrawler.crawler.user.security.role;

import com.mhs.WebCrawler.crawler.user.security.permission.UserPermission;

import java.util.List;
import java.util.Set;

public interface UserRoleService {

    UserRole findByName(String name);

    UserRole findByNameIfNotExistsCreate(String name,Set<UserPermission> permissions);
    List<UserRole> findAll();
}
