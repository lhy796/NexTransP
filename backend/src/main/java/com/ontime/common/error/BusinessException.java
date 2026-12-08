package com.ontime.common.error;

import org.springframework.http.HttpStatus;

import lombok.Getter;

/**
 * 서비스 로직에서 의도적으로 던지는 예외. 상태 코드와 오류 코드를 함께 담는다.
 */
@Getter
public class BusinessException extends RuntimeException {

    private final HttpStatus status;
    private final String code;

    public BusinessException(HttpStatus status, String code, String message) {
        super(message);
        this.status = status;
        this.code = code;
    }
}
