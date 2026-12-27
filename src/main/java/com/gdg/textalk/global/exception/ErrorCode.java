package com.gdg.textalk.global.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    // 공통
    INVALID_INPUT(HttpStatus.BAD_REQUEST, "잘못된 요청입니다."),
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "서버 내부 오류가 발생했습니다."),

    // 인증
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다."),
    ACCESS_DENIED(HttpStatus.FORBIDDEN, "접근 권한이 없습니다."),

    // 사용자
    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "사용자를 찾을 수 없습니다."),

    // 문장
    SENTENCE_NOT_FOUND(HttpStatus.NOT_FOUND, "등록된 문장이 없습니다."),

    // 학습
    SESSION_NOT_FOUND(HttpStatus.NOT_FOUND, "학습 세션을 찾을 수 없습니다."),
    WEEKLY_TARGET_NOT_FOUND(HttpStatus.NOT_FOUND, "이번 주에 피드백이 완료된 학습 기록이 없습니다."),
    INVALID_LEARNING_STEP(HttpStatus.BAD_REQUEST, "학습 단계가 올바르지 않습니다."),
    SESSION_ALREADY_COMPLETED(HttpStatus.CONFLICT, "이미 완료된 학습 세션입니다."),
    NOTIFICATION_NOT_FOUND(HttpStatus.NOT_FOUND, "알림을 찾을 수 없습니다."),

    // 음성 파일
    EMPTY_AUDIO_FILE(HttpStatus.BAD_REQUEST, "음성 파일이 비어있습니다."),
    INVALID_AUDIO_FILE(HttpStatus.BAD_REQUEST, "음성 파일만 업로드할 수 있습니다."),

    // AI
    AI_RESPONSE_ERROR(HttpStatus.BAD_GATEWAY, "AI 응답 처리에 실패했습니다."),
    AI_SERVICE_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE, "AI 서비스를 이용할 수 없습니다."),
    AI_TIMEOUT(HttpStatus.GATEWAY_TIMEOUT, "AI 응답 시간이 초과되었습니다.");

    private final HttpStatus status;
    private final String message;
}
