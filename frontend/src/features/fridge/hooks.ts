/**
 * 파일명 : hooks.ts
 * 설명   : 내 냉장고 화면에서 쓰는 Query 훅
 *          - useFridgeItems: 보관 중 / 지난 재료 목록
 *          - 실패는 화면에서 ErrorState로 보여 주므로 전역 토스트를 끈다 (meta.silent)
 * 작성자 : 김승주
 * 작성일 : 2026-12-21
 */
import { useQuery } from '@tanstack/react-query';
import { queryKeys } from '@/lib/query-keys';
import { fridgeApi } from './api';
import type { FridgeListParams } from './types';

export function useFridgeItems(params: FridgeListParams) {
  return useQuery({
    queryKey: queryKeys.fridge.list(params),
    queryFn: () => fridgeApi.list(params),
    meta: { silent: true },
  });
}
