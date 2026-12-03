/**
 * 파일명 : package-info.java
 * 설명   : 공통 에러 처리 패키지
 *
 * <h2>흐름</h2>
 * <pre>
 * 서비스에서 문제 발견
 *  → throw new BusinessException(CommonErrorCode.NOT_FOUND)   예외 던짐
 *  → GlobalExceptionHandler가 받음                              한 곳에서 처리
 *  → ErrorResponse로 JSON 만들어 응답
 *  → { "error": { "code": "NOT_FOUND", "message": "...", "details": null, "traceId": "..." } }
 * </pre>
 * 컨트롤러마다 try-catch를 쓰지 않는다. 던지기만 하면 한 곳에서 같은 모양으로 응답한다.
 *
 * <h2>파일 역할 (읽는 순서)</h2>
 * <ol>
 *   <li>ErrorCode: 에러 코드의 규칙. 상태 코드, 코드, 메시지를 갖는다는 약속(인터페이스)</li>
 *   <li>CommonErrorCode: 공통 에러 목록(enum). 도메인 전용 에러는 XxxErrorCode를 같은 방식으로 만든다</li>
 *   <li>BusinessException: 에러 코드를 들고 던지는 예외</li>
 *   <li>ErrorResponse, FieldErrorDetail: 프론트에 보낼 JSON 모양</li>
 *   <li>GlobalExceptionHandler: 모든 예외를 받아 종류별로 응답하는 곳</li>
 * </ol>
 *
 * <h2>예외별 응답</h2>
 * <pre>
 * BusinessException        → 들고 온 에러 코드 그대로
 * 입력값 검증 실패(@Valid)   → 400 VALIDATION_ERROR + 틀린 칸 목록
 * JSON 깨짐, 타입 틀림       → 400 INVALID_REQUEST
 * 없는 주소                 → 404 NOT_FOUND
 * 그 외 모든 예외            → 500 INTERNAL_ERROR (로그에 스택트레이스)
 * </pre>
 *
 * <h2>기능 개발할 때 하는 일</h2>
 * <ol>
 *   <li>도메인 에러 enum에 에러 추가 (예: FridgeErrorCode.FRIDGE_NOT_FOUND)</li>
 *   <li>throw new BusinessException(FridgeErrorCode.FRIDGE_NOT_FOUND);</li>
 * </ol>
 * ErrorResponse와 GlobalExceptionHandler는 거의 건드리지 않는다.
 *
 * 작성자 : 승주
 * 작성일 : 2026-12-03
 */
package com.fridgeraid.backend.global;
