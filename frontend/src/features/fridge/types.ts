/**
 * 파일명 : types.ts
 * 설명   : 내 냉장고(F-07) API 타입
 *          - 노션 "ERD·API 명세_냉장고"의 GET /api/fridge/ingredients 응답 모양을 옮겼다.
 *          - TODO: 백엔드 API가 올라오면 `pnpm gen:api`로 만든 src/types/api.d.ts 타입으로 바꾼다.
 * 작성자 : 김승주
 * 작성일 : 2026-12-21
 */
export type Storage = 'FRIDGE' | 'FREEZER' | 'ROOM';

/** active: 기한 안 지남(기본), expired: 지난 재료 */
export type FridgeStatus = 'active' | 'expired';

/** expiry: 유통기한 임박순(기본), created: 등록순 */
export type FridgeSort = 'expiry' | 'created';

export type FridgeListParams = { status: FridgeStatus; sort: FridgeSort };

export type FridgeItem = {
  id: number;
  ingredientId: number | null;
  name: string;
  isRegistered: boolean;
  quantity: number | null;
  unit: string | null;
  storage: Storage;
  expiresAt: string | null; // 'YYYY-MM-DD'
  isExpiryEstimated: boolean;
  daysLeft: number | null;
};

export type FridgeListResponse = {
  items: FridgeItem[];
  expiringSoonCount: number;
};
