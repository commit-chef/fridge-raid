/**
 * 파일명 : messages.ts
 * 설명   : 화면에 보여 줄 공통 문구 모음
 *          - 에러는 서버가 보낸 message를 먼저 쓰고, 없을 때만 여기 문구를 쓴다.
 *          - NETWORK_ERROR, UNKNOWN은 서버 응답이 없을 때라 프론트에서만 쓴다.
 * 작성자 : 김승주
 * 작성일 : 2026-12-19
 */
export const ERROR_MESSAGES: Record<string, string> = {
  VALIDATION_ERROR: '입력값을 확인해 주세요.',
  INVALID_REQUEST: '잘못된 요청이에요.',
  UNAUTHORIZED: '로그인이 필요해요.',
  FORBIDDEN: '접근 권한이 없어요.',
  NOT_FOUND: '요청한 정보를 찾을 수 없어요.',
  METHOD_NOT_ALLOWED: '지원하지 않는 요청 방식이에요.',
  CONFLICT: '이미 처리된 요청이에요.',
  FILE_TOO_LARGE: '파일 용량이 너무 커요.',
  RATE_LIMITED: '요청이 너무 많아요. 잠시 후 다시 시도해 주세요.',
  INTERNAL_ERROR: '잠시 후 다시 시도해 주세요.',
  AI_ERROR: 'AI 응답을 받지 못했어요. 잠시 후 다시 시도해 주세요.',
  AI_TIMEOUT: 'AI 응답이 늦어지고 있어요. 잠시 후 다시 시도해 주세요.',
  SERVICE_UNAVAILABLE: '서비스를 잠시 이용할 수 없어요.',
  NETWORK_ERROR: '서버에 연결할 수 없어요. 인터넷 연결을 확인해 주세요.',
  UNKNOWN: '알 수 없는 오류가 발생했어요.',
};

export const TOAST_MESSAGES = {
  saved: '저장했어요',
  added: '추가했어요',
  deleted: '삭제했어요',
};

/** 에러 객체에서 사용자에게 보여 줄 문구를 꺼낸다 */
export function getErrorMessage(error: unknown): string {
  if (error && typeof error === 'object' && 'code' in error) {
    const e = error as { code: string; message?: string };
    return e.message || ERROR_MESSAGES[e.code] || ERROR_MESSAGES.UNKNOWN;
  }
  return ERROR_MESSAGES.UNKNOWN;
}
