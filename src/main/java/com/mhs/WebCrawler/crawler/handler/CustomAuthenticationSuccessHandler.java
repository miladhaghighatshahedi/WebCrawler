package com.mhs.WebCrawler.crawler.handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mhs.securityService.auth.dto.AuthenticationResponse;
import com.mhs.securityService.auth.jwt.TokenService;
import com.mhs.securityService.auth.model.ClientIp;
import com.mhs.securityService.auth.service.BruteForceProtectionService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class CustomAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    private final TokenService tokenService;
    private final BruteForceProtectionService bruteForceProtectionService;
    private final ClientIp clientIp;
    private final ObjectMapper mapper;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {


        AuthenticationResponse authenticationResponse = tokenService.generateToken(authentication);
        bruteForceProtectionService.loginSucceeded(clientIp.getClientIP(),authentication.getName());

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(mapper.writeValueAsString(authenticationResponse));
    }

}
