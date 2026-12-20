/**
 * 파일명 : api-error.ts
 * 설명   : API 실패를 담는 에러. 백엔드 공통 에러 형식 { error: { code, message, details, traceId } }을 그대로 옮긴다.
 *          - 서버에 닿지 못하면(서버 꺼짐, CORS, 인터넷 끊김) status 0, code NETWORK_ERROR
 *          - 화면에서는 error.code로 분기하고, error.message를 사용자에게 보여 준다.
 * 작성자 : 김승주
 * 작성일 : 2026-12-19
 */
export class ApiError extends Error {
  constructor(
    public readonly status: number,
    public readonly code: string,
    message: string,
    public readonly details: unknown = null,
    public readonly traceId: string | null = null,
  ) {
    super(message);
    this.name = 'ApiError';
  }
}

/** 백엔드 에러 응답 모양 */
export type ErrorBody = {
  error: { code: string; message: string; details: unknown; traceId: string | null };
};

/** 검증 실패(VALIDATION_ERROR)일 때 details에 들어오는 항목 */
export type FieldErrorDetail = { field: string; reason: string };
