/**
 * 파일명 : page.test.tsx (fridge)
 * 설명   : S-30 내 냉장고 화면 테스트 (API는 가짜로 대체)
 * 작성자 : 김승주
 * 작성일 : 2026-12-21
 */
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { fireEvent, render, screen, within } from '@testing-library/react';
import { afterEach, expect, test, vi } from 'vitest';
import { ApiError } from '@/lib/api/api-error';
import type { FridgeItem, FridgeListParams } from '@/features/fridge/types';
import FridgePage from './page';

const list = vi.fn();
vi.mock('@/features/fridge/api', () => ({
  fridgeApi: { list: (p: FridgeListParams) => list(p) },
}));
vi.mock('next/navigation', () => ({
  useRouter: () => ({ push: vi.fn(), back: vi.fn() }),
}));

afterEach(() => {
  vi.clearAllMocks();
  document.body.innerHTML = '';
});

function item(partial: Partial<FridgeItem>): FridgeItem {
  return {
    id: 1,
    ingredientId: 1,
    name: '우유',
    isRegistered: true,
    quantity: 1,
    unit: '개',
    storage: 'FRIDGE',
    expiresAt: '2999-01-01',
    isExpiryEstimated: false,
    daysLeft: null,
    ...partial,
  };
}

function renderPage() {
  render(
    <QueryClientProvider
      client={
        new QueryClient({ defaultOptions: { queries: { retry: false } } })
      }
    >
      <FridgePage />
    </QueryClientProvider>,
  );
}

test('보관 위치별로 묶어서 보여 주고 탭에 개수가 붙는다', async () => {
  list.mockImplementation(({ status }: FridgeListParams) =>
    Promise.resolve(
      status === 'active'
        ? {
            items: [
              item({ id: 1, name: '우유', storage: 'FRIDGE' }),
              item({
                id: 2,
                name: '돼지고기',
                storage: 'FREEZER',
                quantity: 300,
                unit: 'g',
              }),
            ],
            expiringSoonCount: 0,
          }
        : {
            items: [item({ id: 3, name: '두부', expiresAt: '2000-01-01' })],
            expiringSoonCount: 0,
          },
    ),
  );
  renderPage();

  const fridge = await screen.findByRole('region', { name: '냉장' });
  expect(within(fridge).getByText('우유')).toBeDefined();
  expect(
    within(screen.getByRole('region', { name: '냉동' })).getByText('300g'),
  ).toBeDefined();
  expect(screen.queryByRole('region', { name: '실온' })).toBeNull();
  expect(await screen.findByRole('tab', { name: '보관 중 2' })).toBeDefined();
  expect(await screen.findByRole('tab', { name: '지난 재료 1' })).toBeDefined();
});

test('지난 재료 탭을 누르면 지난 재료 목록을 보여 준다', async () => {
  list.mockImplementation(({ status }: FridgeListParams) =>
    Promise.resolve({
      items:
        status === 'expired'
          ? [item({ id: 3, name: '두부', expiresAt: '2000-01-01' })]
          : [],
      expiringSoonCount: 0,
    }),
  );
  renderPage();

  fireEvent.click(await screen.findByRole('tab', { name: /지난 재료/ }));
  expect(await screen.findByText('두부')).toBeDefined();
  expect(screen.getByText('지남')).toBeDefined();
});

test('재료가 없으면 빈 냉장고 안내를 보여 준다', async () => {
  list.mockResolvedValue({ items: [], expiringSoonCount: 0 });
  renderPage();
  expect(await screen.findByText('냉장고가 비어 있어요')).toBeDefined();
  expect(
    screen.getByRole('button', { name: '재료 넣으러 가기' }),
  ).toBeDefined();
});

test('불러오지 못하면 오류 안내와 다시 시도 버튼을 보여 준다', async () => {
  list.mockRejectedValue(new ApiError(0, 'NETWORK_ERROR', ''));
  renderPage();
  const alert = await screen.findByRole('alert');
  expect(within(alert).getByText('목록을 불러오지 못했어요')).toBeDefined();

  list.mockResolvedValue({
    items: [item({ name: '계란' })],
    expiringSoonCount: 0,
  });
  fireEvent.click(within(alert).getByRole('button', { name: '다시 시도' }));
  expect(await screen.findByText('계란')).toBeDefined();
});
