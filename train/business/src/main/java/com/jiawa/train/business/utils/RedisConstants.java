package com.jiawa.train.business.utils;

public class RedisConstants {
    //缓存空值
    public static final String NULL_VALUE = "_NULL_";
    //缓存空值过期时间
    public static final long NULL_CACHE_EXPIRE_MINUTES = 5;
    //缓存车票信息
    public static final String CACHE_DAILY_TRAIN_TICKET_PREFIX = "cache:daily_train_ticket:";
    //缓存车票信息的版本号
    public static final String CACHE_DAILY_TRAIN_TICKET_VERSION_PREFIX = "cache:daily_train_ticket:version:";
    //锁车票信息
    public static final String LOCK_DAILY_TRAIN_TICKET_PREFIX = "lock:daily_train_ticket:";
    //缓存令牌信息
    public static final String CACHE_SK_TOKEN_PREFIX = "cache:sk_token:";
    //逻辑过期时间
    public static final long LOGIC_EXPIRE_MINUTES = 3;
    // Redis实际过期时间：比逻辑过期时间长一些
    public static final long REDIS_EXPIRE_MINUTES = 7;
}
