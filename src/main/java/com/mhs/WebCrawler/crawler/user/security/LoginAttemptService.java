package com.mhs.WebCrawler.crawler.user.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Service
public class LoginAttemptService {

    private static final Logger logger = LoggerFactory.getLogger(LoginAttemptService.class);

    private final int MAX_ATTEMPTS = 5;
    private final long LOCK_TIME_LIMITS = TimeUnit.MINUTES.toMillis(20);

    private final ConcurrentHashMap<String,Attempt> attemptsCache = new ConcurrentHashMap<String, Attempt>();


    public void loginFailed(String ip,String username){
        logger.info("LoginAttemptService: login failed");
        String key = generateKey(ip, username);

        Attempt attempt = attemptsCache.getOrDefault(key, new Attempt(0, System.currentTimeMillis()));
        int newAttempts = attempt.getAttempts() + 1;
        attemptsCache.put(key,new Attempt(newAttempts,System.currentTimeMillis()));
        logger.info("LoginAttemptService: login failed : attempt number {}",newAttempts);
    }

    public void loginSucceeded(String ip, String username) {
        String key = generateKey(ip, username);
        attemptsCache.remove(key);
    }


    public boolean isBlocked(String ip, String username){
        String key = generateKey(ip, username);

        Attempt attempt = attemptsCache.get(key);
        if(attempt == null){
            return false;
        }
        if (attempt.getAttempts() >= MAX_ATTEMPTS){
            if(System.currentTimeMillis() - attempt.lastAttemptsTime > LOCK_TIME_LIMITS){
                attemptsCache.remove(key);
                return false;
            }
            logger.info("LoginAttemptService: user blocked : attempt number {}",attempt.getAttempts());
            return true;
        }
        return false;
    }

    private String generateKey(String ip, String username) {
        return ip + ":" + username;
    }

    private static class Attempt {

        private final int attempts;
        private final long lastAttemptsTime;

        public Attempt(int attempts, long lastAttemptsTime) {
            this.attempts = attempts;
            this.lastAttemptsTime = lastAttemptsTime;
        }

        public int getAttempts() {
            return attempts;
        }

        public long getLastAttemptsTime() {
            return lastAttemptsTime;
        }
    }

}
