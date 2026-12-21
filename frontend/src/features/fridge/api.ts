/**
 * 파일명 : api.ts
 * 설명   : 내 냉장고(F-07) API 호출
 *          - list: GET /api/fridge/ingredients?status=&sort= (페이지 없이 전부 받는다)
 * 작성자 : 김승주
 * 작성일 : 2026-12-21
 */
import { api } from '@/lib/api/client';
import type { FridgeListParams, FridgeListResponse } from './types';

export const fridgeApi = {
  list: (params: FridgeListParams) =>
    api.get<FridgeListResponse>('/api/fridge/ingredients', params),
};
