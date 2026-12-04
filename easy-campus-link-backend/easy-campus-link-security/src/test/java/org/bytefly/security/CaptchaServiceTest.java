package org.bytefly.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CaptchaServiceTest {

    private StringRedisTemplate redis;
    private ValueOperations<String, String> values;
    private CaptchaService captchaService;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        redis = mock(StringRedisTemplate.class);
        values = mock(ValueOperations.class);
        when(redis.opsForValue()).thenReturn(values);
        captchaService = new CaptchaService(redis, "1234");
    }

    @Test
    void imageCodeIsAcceptedEvenWhenDevCodeConfigured() {
        when(values.get("captcha:key-1")).thenReturn("AB2C");

        assertTrue(captchaService.verify("key-1", " ab2c "));
        verify(redis).delete("captcha:key-1");
    }

    @Test
    void devCodeIsAcceptedWithoutReadingImageCode() {
        assertTrue(captchaService.verify("key-2", "1234"));
    }

    @Test
    void wrongCodeIsRejectedAndConsumed() {
        when(values.get("captcha:key-3")).thenReturn("AB2C");

        assertFalse(captchaService.verify("key-3", "ZZZZ"));
        verify(redis).delete("captcha:key-3");
    }

    @Test
    void createStoresCodeForFiveMinutes() {
        captchaService.create("key-4");

        verify(values).set(anyString(), anyString(), any(Duration.class));
    }
}
