package com.mhs.WebCrawler.crawler.user;

import com.mhs.WebCrawler.crawler.user.helper.UserDTO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/auth")
public class UserController {

    private final UserService userService;
    private final AuthenticationManager authenticationManager;


    public UserController(UserService userService,
                          AuthenticationManager authenticationManager) {
        this.userService = userService;
        this.authenticationManager = authenticationManager;
    }

    @GetMapping("/login")
    public String showLoginPage(){
        return "/login";
    }

    @GetMapping("/register")
    public String showUserRegistrationPage(Model model){
        model.addAttribute("userDto",new UserDTO());
        return "/register";
    }

    @GetMapping("/forgot")
    public String showForgotForm() {
        return "forgot-password"; // returns forgot-password.html
    }

    @PostMapping("/register")
    public String registerUser(@ModelAttribute("userDto") UserDTO userDTO, Model model, RedirectAttributes redirectAttributes){
        try {
            userService.registerUser(userDTO);
            redirectAttributes.addFlashAttribute("success","Registration Successful!");
            return "redirect:/auth/login?registered=true";
        }catch (Exception ex){
            model.addAttribute("error","Username already taken or internal error!");
            return "/register";
        }
    }

    @PostMapping("/registerWithDashbaord")
    public String registerUser(@ModelAttribute("userDto") UserDTO userDTO, HttpServletRequest httpServletRequest){

        userService.registerUser(userDTO);
        UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
                userDTO.getUsername(),
                userDTO.getPassword()
        );

        Authentication authentication = authenticationManager.authenticate(authenticationToken);

        SecurityContextHolder.getContext().setAuthentication(authentication);

        HttpSession session = httpServletRequest.getSession(true);
        session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                SecurityContextHolder.getContext());

        return "redirect:/user/dashboard";
    }

    @PostMapping("/forgot")
    public String handleForgot(@RequestParam String email, Model model) {
        model.addAttribute("message", "If the email is correct, a reset link has been sent.");
        return "forgot-password";
    }

}
