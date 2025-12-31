package org.bytefly.constant;

import java.time.Duration;

public class RedisConstant {

    private static final String REDIS_KEY_PREFIX = "campus";
    public static final String REDIS_KEY_USER_TOKEN = REDIS_KEY_PREFIX + ":user:token:";
    public static final String REDIS_KEY_USER_INFO = REDIS_KEY_PREFIX + ":user:info:";
    public static final String REDIS_KEY_USER_KAPTCHA = REDIS_KEY_PREFIX + ":user:kaptcha:";

    public static final Duration REDIS_EXPIRE_TIME_5MINUTES = Duration.ofMinutes(5);

}
