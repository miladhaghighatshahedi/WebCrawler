package com.mhs.WebCrawler.crawler.user.security;

import com.mhs.WebCrawler.crawler.user.User;

import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Component
@AllArgsConstructor
public class CustomAuthenticationProvider implements AuthenticationProvider {

    private static final Logger logger = LoggerFactory.getLogger(CustomAuthenticationProvider.class);

    private final CustomUserDetailsService customUserDetailsService;
    private final CustomArgon2PasswordEncoder customArgon2PasswordEncoder;
    private final LoginAttemptService loginAttemptService;

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        logger.info("****CustomAuthenticationProvider: calling authenticate method****");


        String username = authentication.getName();
        String rawPassword = authentication.getCredentials().toString();
        String ip = getClientIP();
        logger.info("CustomAuthenticationProvider: the entered username and password are {} {}",username,rawPassword);


        if (loginAttemptService.isBlocked(ip,username)) {
            logger.error("CustomAuthenticationProvider: User {} is blocked due to too many failed login attempts", username);
            throw new LockedException("Too many failed login attempts. Please try again later.");
        }

        try {
             User user = customUserDetailsService.loadDomainUserByUsername(username);

              String encodedPassword = user.getPassword();

                if (!customArgon2PasswordEncoder.matches(rawPassword ,encodedPassword)) {
                    logger.error("CustomAuthenticationProvider: the raw password and the encoded password are not matching!");
                    loginAttemptService.loginFailed(ip,username);
                    throw new BadCredentialsException("CustomAuthenticationProvider: Invalid username or password");
                }

                logger.info("CustomAuthenticationProvider: the raw password and the encoded password are matching");
                loginAttemptService.loginSucceeded(ip,username);
                return new UsernamePasswordAuthenticationToken(
                        username,
                        rawPassword,
                        CustomAuthorityUtils.getAuthorities(user.getRoles())
                );

        }catch (UsernameNotFoundException exception){
            throw new BadCredentialsException("");
        } catch (Exception e){
            throw new InternalAuthenticationServiceException("CustomAuthenticationProvider:An internal error occurred while trying to authenticate the user.", e);
        }

    }

    @Override
    public boolean supports(Class<?> authentication) {
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
    }

    private String getClientIP() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            HttpServletRequest request = attributes.getRequest();
            String xfHeader = request.getHeader("X-Forwarded-For");
            if (xfHeader == null){
                return request.getRemoteAddr();
            }
            return xfHeader.split(",")[0];
        } catch (Exception e) {
            return "UNKNOWN";
        }
    }
}
