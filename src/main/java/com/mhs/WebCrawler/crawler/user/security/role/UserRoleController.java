package com.mhs.WebCrawler.crawler.user.security.role;


import com.mhs.WebCrawler.crawler.user.security.permission.UserPermission;
import com.mhs.WebCrawler.crawler.user.security.permission.UserPermissionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/roles")
public class UserRoleController {

    private final UserRoleService userRoleService;

    private final UserPermissionService userPermissionService;

    public UserRoleController(UserRoleService userRoleService, UserPermissionService userPermissionService) {
        this.userRoleService = userRoleService;
        this.userPermissionService = userPermissionService;
    }


    @GetMapping("/create")
    public String getRoleForm(Model model){
        model.addAttribute("role",new UserRole());
        model.addAttribute("permissions",userPermissionService.findAll());
        return "/admin/create-role";
    }

    @PostMapping("/create")
    public String createRole(@ModelAttribute UserRole role, @RequestParam List<Long> permissionsID){

        Set<UserPermission> permissions = userPermissionService.findAll().stream()
                .filter(p -> permissionsID.contains(p.getId()))
                .collect(Collectors.toSet());

        role.setPermissions(permissions);
        //userRoleService.createRole(role.getName(),permissions);

        return "redirect:/roles/role-list";
    }


    @GetMapping("/list")
    public String listRoles(Model model){
        model.addAttribute("roles",userRoleService.findAll());
        return "/admin/role-list";
    }

}
