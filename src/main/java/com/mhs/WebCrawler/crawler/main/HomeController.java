package com.mhs.WebCrawler.crawler.main;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class HomeController {

    @RequestMapping("/")
    public String homePage(){
        return "home";
    }

    @RequestMapping("/auth/login")
    public String userAuthLoginPage(){
        return "/login";
    }

    @PostMapping("/clear-error")
    @ResponseBody
    public void clearErrorMessage(HttpSession session) {
        session.removeAttribute("errorMessage");
    }

    @RequestMapping("/admin")
    public String adminPage(){
        return "/admin/admin";
    }

    @RequestMapping("/user/dashboard")
    public String userPage(){
        return "/user/dashboard";
    }

    @RequestMapping("/user/setting")
    public String userSettingPage(){
        return "/user/setting";
    }

    @RequestMapping("/user/analysis")
    public String userAnalysisPage(){
        return "/user/analysis";
    }

    @RequestMapping("/user/product")
    public String userProductPage(){
        return "/user/product";
    }

    @RequestMapping("/user/topUp")
    public String userTopUpPage(){
        return "/user/topUp";
    }

    @RequestMapping("/user/payments")
    public String userPaymentsPage(){
        return "/user/payments";
    }

    @RequestMapping("/user/message")
    public String userMessagePage(){
        return "/user/message";
    }



    @RequestMapping("/user/support")
    public String userSupportPage(){
        return "/user/support";
    }

}
