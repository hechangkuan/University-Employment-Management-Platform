package com.campus.recruitment.common.util;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
public class RedisUtil {

    private final RedisTemplate<String, Object> redisTemplate;

    public void set(String key, Object value) {
        redisTemplate.opsForValue().set(key, value);
    }

    public void set(String key, Object value, long timeout, TimeUnit unit) {
        redisTemplate.opsForValue().set(key, value, timeout, unit);
    }

    public <T> T get(String key) {
        return (T) redisTemplate.opsForValue().get(key);
    }

    public boolean delete(String key) {
        return Boolean.TRUE.equals(redisTemplate.delete(key));
    }

    public boolean hasKey(String key) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }

    public long getExpire(String key) {
        return redisTemplate.getExpire(key);
    }

    public boolean expire(String key, long timeout, TimeUnit unit) {
        return Boolean.TRUE.equals(redisTemplate.expire(key, timeout, unit));
    }

    // Verification code
    public void saveVerificationCode(String target, String code) {
        set("captcha:" + target, code, 5, TimeUnit.MINUTES);
    }

    public String getVerificationCode(String target) {
        return get("captcha:" + target);
    }

    public boolean verifyCode(String target, String code) {
        String saved = getVerificationCode(target);
        return saved != null && saved.equals(code);
    }

    public void deleteVerificationCode(String target) {
        delete("captcha:" + target);
    }

    // Login attempt tracking
    public void incrementLoginAttempts(String username) {
        String key = "login:attempts:" + username;
        Integer attempts = get(key);
        if (attempts == null) {
            set(key, 1, 15, TimeUnit.MINUTES);
        } else {
            set(key, attempts + 1, 15, TimeUnit.MINUTES);
        }
    }

    public int getLoginAttempts(String username) {
        Integer attempts = get("login:attempts:" + username);
        return attempts != null ? attempts : 0;
    }

    public void resetLoginAttempts(String username) {
        delete("login:attempts:" + username);
    }

    public boolean isLoginLocked(String username) {
        return getLoginAttempts(username) >= 5;
    }

    // Token blacklist
    public void blacklistToken(String token, long expiration) {
        set("token:blacklist:" + token, true, expiration, TimeUnit.SECONDS);
    }

    public boolean isTokenBlacklisted(String token) {
        return hasKey("token:blacklist:" + token);
    }
}
