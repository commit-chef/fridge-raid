package com.fridgeraid.backend.global.error;

import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * 파일명 : GlobalExceptionHandler.java
 * 설명   : 컨트롤러에서 발생한 모든 예외를 받아 ErrorResponse 형식으로 응답한다.
 *          - BusinessException: 우리가 던진 예외. ErrorCode 그대로 응답한다.
 *          - Spring 예외: 종류별로 공통 ErrorCode로 바꿔 응답한다.
 *          - 그 외 모든 예외: 500 INTERNAL_ERROR로 응답하고 스택트레이스를 error 로그로 남긴다.
 *          로그 레벨)
 *            - 4xx: 사용자 입력 문제라 info
 *            - 5xx: 서버 문제라 error (스택트레이스 포함)
 *          참고)
 *            - 필터에서 막히는 401/403(토큰 없음, 권한 없음)은 여기 오지 않는다.
 *              Security의 EntryPoint, AccessDeniedHandler에서 따로 처리한다.
 * 작성자 : 김승주
 * 작성일 : 2026-12-02
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

	/** 우리가 직접 던진 예외 */
	@ExceptionHandler(BusinessException.class)
	public ResponseEntity<ErrorResponse> handleBusiness(BusinessException e) {
		ErrorCode errorCode = e.getErrorCode();
		if (errorCode.getStatus().is5xxServerError()) {
			log.error("[{}] {}", errorCode.getCode(), e.getMessage(), e);
		} else {
			log.info("[{}] {}", errorCode.getCode(), e.getMessage());
		}
		return toResponse(errorCode, e.getDetails());
	}

	/** @Valid @RequestBody 검증 실패 (필드별 오류 목록을 details로) */
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException e) {
		List<FieldErrorDetail> details = e.getBindingResult()
			.getFieldErrors()
			.stream()
			.map(FieldErrorDetail::from)
			.toList();
		log.info("[VALIDATION_ERROR] {}", details);
		return toResponse(CommonErrorCode.VALIDATION_ERROR, details);
	}

	/** @RequestParam, @PathVariable 등 파라미터 검증 실패 */
	@ExceptionHandler(HandlerMethodValidationException.class)
	public ResponseEntity<ErrorResponse> handleMethodValidation(HandlerMethodValidationException e) {
		List<FieldErrorDetail> details = e.getParameterValidationResults()
			.stream()
			.flatMap(result -> result.getResolvableErrors()
				.stream()
				.map(error -> new FieldErrorDetail(
					result.getMethodParameter().getParameterName(), error.getDefaultMessage())))
			.toList();
		log.info("[VALIDATION_ERROR] {}", details);
		return toResponse(CommonErrorCode.VALIDATION_ERROR, details);
	}

	/** JSON 형식 오류, 파라미터 타입 불일치, 필수 파라미터 누락 */
	@ExceptionHandler({
		HttpMessageNotReadableException.class,
		MethodArgumentTypeMismatchException.class,
		MissingServletRequestParameterException.class
	})
	public ResponseEntity<ErrorResponse> handleInvalidRequest(Exception e) {
		log.info("[INVALID_REQUEST] {}", e.getMessage());
		return toResponse(CommonErrorCode.INVALID_REQUEST, null);
	}

	/** 없는 주소 요청 */
	@ExceptionHandler(NoResourceFoundException.class)
	public ResponseEntity<ErrorResponse> handleNotFound(NoResourceFoundException e) {
		log.info("[NOT_FOUND] {}", e.getMessage());
		return toResponse(CommonErrorCode.NOT_FOUND, null);
	}

	/** 지원하지 않는 HTTP 메서드 (예: GET만 있는데 POST 요청) */
	@ExceptionHandler(HttpRequestMethodNotSupportedException.class)
	public ResponseEntity<ErrorResponse> handleMethodNotAllowed(HttpRequestMethodNotSupportedException e) {
		log.info("[METHOD_NOT_ALLOWED] {}", e.getMessage());
		return toResponse(CommonErrorCode.METHOD_NOT_ALLOWED, null);
	}

	/** 업로드 파일 용량 초과 */
	@ExceptionHandler(MaxUploadSizeExceededException.class)
	public ResponseEntity<ErrorResponse> handleFileTooLarge(MaxUploadSizeExceededException e) {
		log.info("[FILE_TOO_LARGE] {}", e.getMessage());
		return toResponse(CommonErrorCode.FILE_TOO_LARGE, null);
	}

	/** 컨트롤러 안에서 발생한 인증 예외 (필터 단계가 아닌 경우) */
	@ExceptionHandler(AuthenticationException.class)
	public ResponseEntity<ErrorResponse> handleAuthentication(AuthenticationException e) {
		log.info("[UNAUTHORIZED] {}", e.getMessage());
		return toResponse(CommonErrorCode.UNAUTHORIZED, null);
	}

	/** 컨트롤러 안에서 발생한 권한 예외 (@PreAuthorize 등) */
	@ExceptionHandler(AccessDeniedException.class)
	public ResponseEntity<ErrorResponse> handleAccessDenied(AccessDeniedException e) {
		log.info("[FORBIDDEN] {}", e.getMessage());
		return toResponse(CommonErrorCode.FORBIDDEN, null);
	}

	/** 위에서 잡지 못한 모든 예외 (예상하지 못한 서버 오류) */
	@ExceptionHandler(Exception.class)
	public ResponseEntity<ErrorResponse> handleUnexpected(Exception e) {
		log.error("[INTERNAL_ERROR] {}", e.getMessage(), e);
		return toResponse(CommonErrorCode.INTERNAL_ERROR, null);
	}

	private ResponseEntity<ErrorResponse> toResponse(ErrorCode errorCode, Object details) {
		return ResponseEntity.status(errorCode.getStatus()).body(ErrorResponse.of(errorCode, details));
	}
}
