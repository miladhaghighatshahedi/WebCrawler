package com.mhs.WebCrawler.crawler.handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mhs.securityService.auth.model.ClientIp;
import com.mhs.securityService.auth.service.BruteForceProtectionService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.*;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class CustomAuthenticationFailureHandler implements AuthenticationFailureHandler {

    private final BruteForceProtectionService bruteForceProtectionService;
    private final ClientIp clientIp;
    private final ObjectMapper mapper;

    @Override
    public void onAuthenticationFailure(HttpServletRequest request,
                                        HttpServletResponse response,
                                        AuthenticationException exception) throws IOException, ServletException {

        String username = request.getParameter("username");
        String ip = clientIp.getClientIP();

        if(username!=null) {
            bruteForceProtectionService.loginFailed(ip, username);
        }

        String errorMessage = "Invalid username or password";

        if (exception instanceof LockedException) {
            errorMessage = "Your account has been locked due to too many failed login attempts. Please try again later.";
        } else if (exception instanceof DisabledException) {
            errorMessage = "Your account is disabled. Please contact support.";
        } else if (exception instanceof AccountExpiredException) {
            errorMessage = "Your account has expired. Please renew your account.";
        } else if (exception instanceof CredentialsExpiredException) {
            errorMessage = "Your credentials have expired. Please reset your password.";
        } else if (exception instanceof BadCredentialsException) {
            errorMessage = "Invalid username or password!";
        }

        Map<String,Object> error = new HashMap<>();
        error.put("timestamp", Instant.now());
        error.put("status", 401);
        error.put("error", "Unauthorized");
        error.put("message", errorMessage);
        error.put("path", request.getRequestURI());

        response.setContentType("application/json");
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.getWriter().write(mapper.writeValueAsString(error));
    }

}
