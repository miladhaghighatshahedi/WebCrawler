package com.mhs.WebCrawler;

import com.mhs.WebCrawler.crawler.user.User;
import com.mhs.WebCrawler.crawler.user.UserService;
import com.mhs.WebCrawler.crawler.user.helper.AdminDTO;
import com.mhs.WebCrawler.crawler.user.helper.UserDTO;
import com.mhs.WebCrawler.crawler.user.security.permission.UserPermission;
import com.mhs.WebCrawler.crawler.user.security.permission.UserPermissionService;
import com.mhs.WebCrawler.crawler.user.security.role.UserRole;
import com.mhs.WebCrawler.crawler.user.security.role.UserRoleService;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.Set;

//@Component
public class DataInitializer implements ApplicationRunner {


    private final UserRoleService roleService;
    private final UserPermissionService permissionService;
    private final UserService userService;


    public DataInitializer(UserRoleService roleService, UserPermissionService permissionService, UserService userService) {
        this.roleService = roleService;
        this.permissionService = permissionService;
        this.userService = userService;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        createPermissionAndRoles();
    }

    private void createPermissionAndRoles(){
        UserPermission permitAddProduct = createPermissionIfNotExist("PERMIT_ADD_PRODUCT");
        UserPermission permitEditProduct = createPermissionIfNotExist("PERMIT_EDIT_PRODUCT");
        UserPermission permitDisableProduct = createPermissionIfNotExist("PERMIT_DISABLE_PRODUCT");
        UserPermission permitViewProduct = createPermissionIfNotExist("PERMIT_VIEW_PRODUCT");
        UserPermission permitDisableUser = createPermissionIfNotExist("PERMIT_MANAGE_USER");

        UserRole roleUser = createRoleIfNotExist("ROLE_USER", Set.of(
                permitAddProduct, permitEditProduct, permitDisableProduct, permitViewProduct, permitDisableUser
        ));


        UserPermission permitAdminManage = createPermissionIfNotExist("PERMIT_ADMIN_MANAGE");
        UserRole roleAdmin = createRoleIfNotExist("ROLE_ADMIN", Set.of(permitAdminManage));


        registerAdminIfNotExists("admin","password");
        registerUserIfNotExists("user","password");


    }

    private UserPermission createPermissionIfNotExist(String name){
        return permissionService.findByNameIfNotExistsCreate(name);
    }

    private UserRole createRoleIfNotExist(String name, Set<UserPermission> permissions){
         return roleService.findByNameIfNotExistsCreate(name,permissions);
    }

    private void registerAdminIfNotExists(String username,String password){
        AdminDTO adminDTO = new AdminDTO();
        adminDTO.setUsername(username);
        adminDTO.setPassword(password);
        userService.registerAdminIfNotExists(adminDTO);
    }

    private void registerUserIfNotExists(String username,String password){
        UserDTO userDTO = new UserDTO();
        userDTO.setUsername(username);
        userDTO.setPassword(password);
        userService.registerUserIfNotExists(userDTO);
    }

}
