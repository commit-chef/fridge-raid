/**
 * 파일명 : utils.test.ts
 * 설명   : 내 냉장고 목록 묶기·수량 표시 테스트
 * 작성자 : 김승주
 * 작성일 : 2026-12-21
 */
import { expect, test } from 'vitest';
import type { FridgeItem, Storage } from './types';
import { formatQuantity, groupByStorage } from './utils';

const item = (id: number, storage: Storage) => ({ id, storage }) as FridgeItem;

test('냉장 → 냉동 → 실온 순서로 묶고, 빈 묶음은 뺀다. 묶음 안 순서는 그대로', () => {
  const groups = groupByStorage([
    item(1, 'ROOM'),
    item(2, 'FRIDGE'),
    item(3, 'ROOM'),
    item(4, 'FRIDGE'),
  ]);
  expect(groups.map((g) => g.label)).toEqual(['냉장', '실온']);
  expect(groups[0].items.map((i) => i.id)).toEqual([2, 4]);
  expect(groups[1].items.map((i) => i.id)).toEqual([1, 3]);
});

test('수량 표시', () => {
  expect(formatQuantity(10, '개')).toBe('10개');
  expect(formatQuantity(1.5, null)).toBe('1.5');
  expect(formatQuantity(null, '개')).toBe('');
});
