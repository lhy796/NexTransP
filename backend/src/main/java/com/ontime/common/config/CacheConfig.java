package com.ontime.common.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;

/**
 * Caffeine 캐시 활성화. 기본 설정은 application.yml의 spring.cache.caffeine.spec.
 * 캐시별로 다른 만료 시간이 필요하면 이 클래스에 CacheManager 설정을 추가한다.
 */
@Configuration
@EnableCaching
public class CacheConfig {
}
