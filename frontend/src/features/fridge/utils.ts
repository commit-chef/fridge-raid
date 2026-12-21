/**
 * 파일명 : utils.ts
 * 설명   : 내 냉장고 목록을 화면에 맞게 바꾸는 함수
 *          - groupByStorage: 냉장 → 냉동 → 실온 순서로 묶는다. 묶음 안 순서는 서버 정렬을 그대로 둔다.
 *          - formatQuantity: 수량·단위를 "10개", "300g"처럼. 수량이 없으면 빈 문자열
 * 작성자 : 김승주
 * 작성일 : 2026-12-21
 */
import type { FridgeItem, Storage } from './types';

export const STORAGE_LABEL: Record<Storage, string> = {
  FRIDGE: '냉장',
  FREEZER: '냉동',
  ROOM: '실온',
};

const STORAGE_ORDER: Storage[] = ['FRIDGE', 'FREEZER', 'ROOM'];

export type StorageGroup = {
  storage: Storage;
  label: string;
  items: FridgeItem[];
};

export function groupByStorage(items: FridgeItem[]): StorageGroup[] {
  return STORAGE_ORDER.map((storage) => ({
    storage,
    label: STORAGE_LABEL[storage],
    items: items.filter((item) => item.storage === storage),
  })).filter((group) => group.items.length > 0);
}

export function formatQuantity(
  quantity: number | null,
  unit: string | null,
): string {
  if (quantity === null || quantity === undefined) return '';
  return `${quantity}${unit ?? ''}`;
}
