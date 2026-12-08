package com.ontime.common.error;

/**
 * 모든 오류 응답의 공통 형식.
 *
 * @param code    오류 종류 (예: INVALID_REQUEST, EXTERNAL_API_ERROR)
 * @param message 사용자에게 보여줄 수 있는 설명
 */
public record ErrorResponse(String code, String message) {
}
