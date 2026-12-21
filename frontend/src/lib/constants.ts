/**
 * 파일명 : constants.ts
 * 설명   : 숫자 제한 모음. 화면과 검증에서 같은 값을 쓴다. (백엔드 검증 값과 맞춘다)
 * 작성자 : 김승주
 * 작성일 : 2026-12-21
 */
export const LIMITS = {
  photoMax: 3, // 사진 최대 3장
  nameMaxLength: 20, // 재료 이름 20자
  pageSize: 20, // 목록 한 번에 20개
  searchDebounceMs: 300, // 검색 입력이 멈춘 뒤 300ms 후 호출
  skeletonDelayMs: 300, // 로딩이 300ms 넘을 때만 스켈레톤 표시
} as const;
