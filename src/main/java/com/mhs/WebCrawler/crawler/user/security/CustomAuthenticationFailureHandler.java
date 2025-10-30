package com.mhs.WebCrawler.crawler.user.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.*;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class CustomAuthenticationFailureHandler extends SimpleUrlAuthenticationFailureHandler {

    private static final Logger logger = LoggerFactory.getLogger(CustomAuthenticationFailureHandler.class);

    @Override
    public void onAuthenticationFailure(HttpServletRequest request,
                                        HttpServletResponse response,
                                        AuthenticationException exception) throws IOException, ServletException {

        logger.error("CustomAuthenticationFailureHandler: Authentication Failure happened with the remote address {}",request.getRemoteUser());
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

        request.getSession().setAttribute("errorMessage", errorMessage);
        response.sendRedirect(request.getContextPath() + "/auth/login?error=true");


//        super.onAuthenticationFailure(request, response, exception);

    }
}
