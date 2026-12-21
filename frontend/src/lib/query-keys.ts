/**
 * 파일명 : query-keys.ts
 * 설명   : TanStack Query 캐시 키 모음
 *          - 키를 한 곳에서 만들어야 저장 후 invalidateQueries로 목록을 새로 고칠 때 오타가 안 난다.
 *          - 기능을 만들 때 여기에 추가한다.
 * 작성자 : 김승주
 * 작성일 : 2026-12-21
 */
import type { FridgeListParams } from '@/features/fridge/types';

export const queryKeys = {
  codes: (group: string) => ['codes', group] as const,
  fridge: {
    all: ['fridge'] as const,
    list: (params: FridgeListParams) => ['fridge', 'list', params] as const,
  },
};
