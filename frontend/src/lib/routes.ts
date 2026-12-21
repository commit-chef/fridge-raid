/**
 * 파일명 : routes.ts
 * 설명   : 화면 주소 모음. 주소를 문자열로 직접 쓰지 않고 ROUTES.fridge처럼 쓴다.
 *          - TAB_ROUTES: 하단 탭이 보이는 화면 (나머지 화면은 탭을 숨긴다)
 * 작성자 : 김승주
 * 작성일 : 2026-12-21
 */
export const ROUTES = {
  home: '/',
  fridge: '/fridge',
  shopping: '/shopping',
  favorites: '/favorites',
  history: '/history',
} as const;

export const TAB_ROUTES: string[] = [
  ROUTES.home,
  ROUTES.fridge,
  ROUTES.shopping,
  ROUTES.favorites,
  ROUTES.history,
];

/** 끝의 / 를 떼서 비교한다 (trailingSlash 설정 때문에 /fridge/ 로 올 수 있음) */
export function normalizePath(path: string): string {
  return path.length > 1 && path.endsWith('/') ? path.slice(0, -1) : path;
}
