package com.mhs.WebCrawler.crawler.user.security.role;

import com.mhs.WebCrawler.crawler.exception.EntityNotFoundException;
import com.mhs.WebCrawler.crawler.user.security.permission.UserPermission;
import jakarta.transaction.Transactional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service

public class UserRoleServiceImpl implements UserRoleService{

    private final UserRoleRepository userRoleRepository;

    public UserRoleServiceImpl(UserRoleRepository userRoleRepository) {
        this.userRoleRepository = userRoleRepository;
    }


    @Override
    public UserRole findByName(String name) {
        return userRoleRepository.findByName(name)
                .orElseThrow(() ->
                        new EntityNotFoundException("role with the given name "+name+" does not exists1")
                );
    }

    @Override
    @Transactional
    public UserRole findByNameIfNotExistsCreate(String name,Set<UserPermission> permissions) {
        return userRoleRepository.findByName(name)
                .orElseGet(() -> {
                    try {
                        UserRole role = new UserRole();
                        role.setName(name);
                        role.setPermissions(permissions);
                        return userRoleRepository.save(role);
                    }catch (DataIntegrityViolationException exception){
                     return userRoleRepository.findByName(name).orElseThrow();
                    }
                });
    }

    @Override
    public List<UserRole> findAll() {
        return userRoleRepository.findAll();
    }

}
