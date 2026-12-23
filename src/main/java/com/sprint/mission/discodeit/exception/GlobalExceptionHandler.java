package com.sprint.mission.discodeit.exception;

import com.sprint.mission.discodeit.dto.response.ErrorResponse;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.Map;
import java.util.NoSuchElementException;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DiscodeitException.class)
    public ResponseEntity<ErrorResponse> handleDiscodeitException(DiscodeitException e) {
        ErrorCode errorCode = e.getErrorCode();
        boolean serverError = errorCode.getStatus().is5xxServerError();

        if (serverError) {
            log.error("서버에서 요청 처리 실패. code={}", errorCode.name(), e);
        } else {
            log.debug("요청 처리 실패. code={}, status={}",
                    errorCode.name(), errorCode.getStatus().value());
        }

        Map<String, Object> details = serverError ? Map.of() : e.getDetails();
        return buildResponse(errorCode, e, e.getTimestamp(), details);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleException(IllegalArgumentException e) {
        log.debug("잘못된 요청으로 처리 실패");
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(e.getMessage());
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<String> handleException(NoSuchElementException e) {
        log.debug("요청한 리소스를 찾을 수 없음");
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleException(Exception e) {
        log.error("요청 처리 중 예상치 못한 오류 발생", e);
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("서버 내부 오류가 발생했습니다.");
    }


    private ResponseEntity<ErrorResponse> buildResponse(
            ErrorCode errorCode,
            Exception exception,
            Instant timestamp,
            Map<String, Object> details
    ) {
        HttpStatus status = errorCode.getStatus();

        ErrorResponse body = new ErrorResponse(
                timestamp,
                errorCode.name(),
                errorCode.getMessage(),
                details,
                exception.getClass().getSimpleName(),
                status.value()
        );

        return ResponseEntity.status(status).body(body);
    }
}
