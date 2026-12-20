/**
 * 파일명 : cn.ts
 * 설명   : 클래스 이름 합치기
 *          - 조건부 클래스: cn('px-4', isActive && 'bg-primary')
 *          - 겹치는 Tailwind 클래스는 뒤의 것이 이긴다: cn('px-4', 'px-2') → 'px-2'
 *            (컴포넌트 기본 스타일을 화면에서 className으로 덮어쓸 수 있게)
 * 작성자 : 김승주
 * 작성일 : 2026-12-19
 */
import { clsx, type ClassValue } from 'clsx';
import { twMerge } from 'tailwind-merge';

export function cn(...inputs: ClassValue[]) {
  return twMerge(clsx(inputs));
}
