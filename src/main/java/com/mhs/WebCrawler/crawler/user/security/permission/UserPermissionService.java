package com.mhs.WebCrawler.crawler.user.security.permission;

import java.util.List;

public interface UserPermissionService {

    UserPermission findByName(String name);

    UserPermission findByNameIfNotExistsCreate(String name);
    List<UserPermission> findAll();

}
