package com.mhs.WebCrawler.crawler.user.security.permission;

import com.mhs.WebCrawler.crawler.exception.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service

public class UserPermissionServiceImpl implements UserPermissionService{

    private final UserPermissionRepository userPermissionRepository;

    public UserPermissionServiceImpl(UserPermissionRepository userPermissionRepository) {
        this.userPermissionRepository = userPermissionRepository;
    }

    @Override
    public UserPermission findByName(String name) {
        return userPermissionRepository.findByName(name)
                .orElseThrow(() ->
                        new EntityNotFoundException("permission with the give name "+name+" does not exists!")
                        );
    }

    @Override
    @Transactional
    public UserPermission findByNameIfNotExistsCreate(String name) {
        return userPermissionRepository.findByName(name)
                .orElseGet(() -> {
                    try{
                        return userPermissionRepository.save(new UserPermission(name));
                    }catch (DataIntegrityViolationException e){
                        return userPermissionRepository.findByName(name).orElseThrow();
                    }
                });
    }


    @Override
    public List<UserPermission> findAll() {
        return userPermissionRepository.findAll();
    }

}
